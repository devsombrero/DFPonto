package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.extrato.ConsultarExtratoUseCase;
import br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.lancamento.BuscarLancamentoUseCase;
import br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.lancamento.RemoverLancamentoUseCase;
import br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.replica.SincronizarApuracaoUseCase;
import br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.replica.SincronizarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.ItemExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.TipoEventoBancoHoras;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.APURACAO_ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.ID_AUTOMATICO;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutrosUseCasesTest {

    @Mock private LancamentoPersistenceOutputPort persistence;
    @Mock private VinculoReplicaOutputPort vinculos;
    @Mock private EventoOutputPort evento;
    @Mock private LoggerOutputPort logger;

    private Evento<?> eventoPublicado() {
        ArgumentCaptor<Evento<?>> publicado = ArgumentCaptor.forClass(Evento.class);
        verify(evento).publicar(publicado.capture());
        return publicado.getValue();
    }

    @Test
    void buscarDeveRetornarOuFalhar() {
        BuscarLancamentoUseCase useCase = new BuscarLancamentoUseCase(persistence, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(BancoHorasFixture.manual()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());

        assertThat(useCase.buscarPorId(ID)).isEqualTo(BancoHorasFixture.retornoManual());
        assertThatThrownBy(() -> useCase.buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Lançamento não encontrado: x");
    }

    @Test
    void removerDeveAceitarApenasLancamentosManuais() {
        RemoverLancamentoUseCase useCase = new RemoverLancamentoUseCase(persistence, evento, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(BancoHorasFixture.manual()));
        when(persistence.buscarPorId(ID_AUTOMATICO)).thenReturn(Optional.of(BancoHorasFixture.automatico()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.remover("x")).isInstanceOf(EntidadeNotFoundException.class);
        assertThatThrownBy(() -> useCase.remover(ID_AUTOMATICO))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Lançamentos automáticos só mudam pelo reprocessamento da apuração");
        useCase.remover(ID);

        verify(persistence).remover(ID);
        verify(persistence, never()).remover(ID_AUTOMATICO);
        assertThat(eventoPublicado().tipo()).isEqualTo(TipoEventoBancoHoras.LANCAMENTO_REMOVIDO);
    }

    @Test
    void extratoDeveAcumularSaldo() {
        ConsultarExtratoUseCase useCase = new ConsultarExtratoUseCase(persistence, logger);
        LocalDate fim = DATA.plusDays(1);
        Lancamento debito = Lancamento.automatico("a2", VINCULO_ID, fim, -20, BancoHorasFixture.AGORA);
        when(persistence.saldoAntesDe(VINCULO_ID, DATA)).thenReturn(100L);
        when(persistence.buscarPorPeriodo(VINCULO_ID, DATA, fim)).thenReturn(List.of(BancoHorasFixture.manual(), debito));
        when(persistence.saldo(VINCULO_ID)).thenReturn(140L);

        RetornoExtrato extrato = useCase.extrato(VINCULO_ID, DATA, fim);

        assertThat(extrato.saldoAnterior()).isEqualTo(100);
        assertThat(extrato.lancamentos()).extracting(ItemExtrato::saldoAcumulado).containsExactly(160L, 140L);
        assertThat(extrato.saldoFinal()).isEqualTo(140);
        assertThat(useCase.saldo(VINCULO_ID).saldoMinutos()).isEqualTo(140);
        assertThatThrownBy(() -> useCase.extrato(VINCULO_ID, fim, DATA))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");
    }

    @Test
    void vinculoDeveSerReplicado() {
        SincronizarVinculoUseCase useCase = new SincronizarVinculoUseCase(vinculos);

        useCase.atualizar(BancoHorasFixture.vinculo());
        useCase.remover(VINCULO_ID);

        verify(vinculos).salvar(BancoHorasFixture.vinculo());
        verify(vinculos).remover(VINCULO_ID);
    }

    private SincronizarApuracaoUseCase sincronizarApuracao() {
        return new SincronizarApuracaoUseCase(persistence, evento, BancoHorasFixture.clock(), logger);
    }

    @Test
    void apuracaoComSaldoDeveGravarLancamentoAutomatico() {
        when(persistence.buscarPorId(ID_AUTOMATICO)).thenReturn(Optional.of(BancoHorasFixture.automatico()));
        when(persistence.salvar(any())).thenAnswer(inv -> inv.getArgument(0));

        sincronizarApuracao().sincronizar(APURACAO_ID, VINCULO_ID, DATA, -45);

        ArgumentCaptor<Lancamento> salvo = ArgumentCaptor.forClass(Lancamento.class);
        verify(persistence).salvar(salvo.capture());
        assertThat(salvo.getValue().id()).isEqualTo(ID_AUTOMATICO);
        assertThat(salvo.getValue().tipo()).isEqualTo(TipoLancamento.DEBITO);
        assertThat(salvo.getValue().minutos()).isEqualTo(-45);
        assertThat(eventoPublicado().tipo()).isEqualTo(TipoEventoBancoHoras.LANCAMENTO_REGISTRADO);
    }

    @Test
    void apuracaoSemMudancaNaoDeveRepublicar() {
        when(persistence.buscarPorId(ID_AUTOMATICO)).thenReturn(Optional.of(BancoHorasFixture.automatico()));

        sincronizarApuracao().sincronizar(APURACAO_ID, VINCULO_ID, DATA, 30);

        verify(persistence, never()).salvar(any());
        verifyNoInteractions(evento);
    }

    @Test
    void apuracaoZeradaDeveRemoverLancamentoAutomatico() {
        when(persistence.buscarPorId(ID_AUTOMATICO)).thenReturn(Optional.of(BancoHorasFixture.automatico()), Optional.empty());

        sincronizarApuracao().sincronizar(APURACAO_ID, VINCULO_ID, DATA, 0);
        sincronizarApuracao().sincronizar(APURACAO_ID, VINCULO_ID, DATA, 0);

        verify(persistence).remover(ID_AUTOMATICO);
        assertThat(eventoPublicado().tipo()).isEqualTo(TipoEventoBancoHoras.LANCAMENTO_REMOVIDO);
    }
}
