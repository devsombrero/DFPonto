package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.BuscarLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper.LancamentoMapper;
import org.springframework.stereotype.Component;

@Component
public class BuscarLancamentoUseCase implements BuscarLancamentoInputPort {

    private final LancamentoPersistenceOutputPort persistence;
    private final LoggerOutputPort logger;

    public BuscarLancamentoUseCase(final LancamentoPersistenceOutputPort persistence, final LoggerOutputPort logger) {
        this.persistence = persistence;
        this.logger = logger;
    }

    @Override
    public RetornoLancamento buscarPorId(String id) {
        logger.info(getClass(), "Buscando lançamento " + id);
        return persistence.buscarPorId(id)
                .map(LancamentoMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException("Lançamento não encontrado: " + id));
    }
}
