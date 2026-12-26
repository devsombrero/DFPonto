package br.com.devsombrero.dfponto.srv.bancohoras.domain.service;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.extrato.ConsultarExtratoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.BuscarLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.RegistrarLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.RemoverLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BancoHorasServiceImpl implements BancoHorasService {

    private final RegistrarLancamentoInputPort registrarLancamentoInputPort;
    private final RemoverLancamentoInputPort removerLancamentoInputPort;
    private final BuscarLancamentoInputPort buscarLancamentoInputPort;
    private final ConsultarExtratoInputPort consultarExtratoInputPort;

    @Override
    public RetornoLancamento registrar(String vinculoId, LocalDate data, TipoLancamento tipo, Integer minutos, String justificativa) {
        return registrarLancamentoInputPort.registrar(vinculoId, data, tipo, minutos, justificativa);
    }

    @Override
    public void remover(String id) {
        removerLancamentoInputPort.remover(id);
    }

    @Override
    public RetornoLancamento buscarPorId(String id) {
        return buscarLancamentoInputPort.buscarPorId(id);
    }

    @Override
    public RetornoExtrato extrato(String vinculoId, LocalDate dataInicio, LocalDate dataFim) {
        return consultarExtratoInputPort.extrato(vinculoId, dataInicio, dataFim);
    }

    @Override
    public RetornoSaldo saldo(String vinculoId) {
        return consultarExtratoInputPort.saldo(vinculoId);
    }
}
