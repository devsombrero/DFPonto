package br.com.devsombrero.dfponto.srv.bancohoras.domain.service;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.extrato.ConsultarExtratoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.BuscarLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.RegistrarLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.RemoverLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BancoHorasServiceImplTest {

    @Mock private RegistrarLancamentoInputPort registrar;
    @Mock private RemoverLancamentoInputPort remover;
    @Mock private BuscarLancamentoInputPort buscar;
    @Mock private ConsultarExtratoInputPort extrato;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        BancoHorasServiceImpl service = new BancoHorasServiceImpl(registrar, remover, buscar, extrato);
        RetornoExtrato retornoExtrato = new RetornoExtrato(VINCULO_ID, DATA, DATA, 0, List.of(), 0);
        RetornoSaldo saldo = new RetornoSaldo(VINCULO_ID, 0);
        when(registrar.registrar(VINCULO_ID, DATA, TipoLancamento.AJUSTE, 60, "j")).thenReturn(BancoHorasFixture.retornoManual());
        when(buscar.buscarPorId(ID)).thenReturn(BancoHorasFixture.retornoManual());
        when(extrato.extrato(VINCULO_ID, DATA, DATA)).thenReturn(retornoExtrato);
        when(extrato.saldo(VINCULO_ID)).thenReturn(saldo);

        assertThat(service.registrar(VINCULO_ID, DATA, TipoLancamento.AJUSTE, 60, "j")).isEqualTo(BancoHorasFixture.retornoManual());
        assertThat(service.buscarPorId(ID)).isEqualTo(BancoHorasFixture.retornoManual());
        assertThat(service.extrato(VINCULO_ID, DATA, DATA)).isEqualTo(retornoExtrato);
        assertThat(service.saldo(VINCULO_ID)).isEqualTo(saldo);
        service.remover(ID);
        verify(remover).remover(ID);
    }
}
