package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.extrato;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.extrato.ConsultarExtratoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.ItemExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper.LancamentoMapper;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class ConsultarExtratoUseCase implements ConsultarExtratoInputPort {

    private final LancamentoPersistenceOutputPort persistence;
    private final LoggerOutputPort logger;

    public ConsultarExtratoUseCase(final LancamentoPersistenceOutputPort persistence, final LoggerOutputPort logger) {
        this.persistence = persistence;
        this.logger = logger;
    }

    @Override
    public RetornoExtrato extrato(String vinculoId, LocalDate dataInicio, LocalDate dataFim) {
        logger.info(getClass(), "Consultando extrato do vínculo " + vinculoId);
        if (dataFim.isBefore(dataInicio)) {
            throw new RequisicaoInvalidaException("Data de fim não pode ser anterior à data de início");
        }
        long saldoAnterior = persistence.saldoAntesDe(vinculoId, dataInicio);
        long saldo = saldoAnterior;
        List<ItemExtrato> itens = new ArrayList<>();
        for (Lancamento lancamento : persistence.buscarPorPeriodo(vinculoId, dataInicio, dataFim)) {
            saldo += lancamento.minutos();
            itens.add(new ItemExtrato(LancamentoMapper.toResponse(lancamento), saldo));
        }
        return new RetornoExtrato(vinculoId, dataInicio, dataFim, saldoAnterior, itens, saldo);
    }

    @Override
    public RetornoSaldo saldo(String vinculoId) {
        logger.info(getClass(), "Consultando saldo do vínculo " + vinculoId);
        return new RetornoSaldo(vinculoId, persistence.saldo(vinculoId));
    }
}
