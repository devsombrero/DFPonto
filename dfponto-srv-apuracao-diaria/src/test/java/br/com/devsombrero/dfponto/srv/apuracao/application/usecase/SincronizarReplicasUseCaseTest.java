package br.com.devsombrero.dfponto.srv.apuracao.application.usecase;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.usecase.replica.SincronizarReplicasUseCase;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SincronizarReplicasUseCaseTest {

    private static final LocalDate D1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate D5 = LocalDate.of(2026, 1, 5);
    private static final LocalDate D10 = LocalDate.of(2026, 1, 10);
    private static final LocalDate D31 = LocalDate.of(2026, 1, 31);

    @Mock private ReplicaPersistenceOutputPort replicas;
    @Mock private CalcularApuracaoInputPort calcular;

    private SincronizarReplicasUseCase useCase() {
        return new SincronizarReplicasUseCase(replicas, calcular);
    }

    private static EscalaReplica escala(LocalDate inicio, LocalDate fim) {
        return new EscalaReplica("e", VINCULO_ID, "j", inicio, fim);
    }

    private static PeriodoReplica periodo(LocalDate inicio, LocalDate fim) {
        return new PeriodoReplica("p", VINCULO_ID, TipoPeriodo.FERIAS, inicio, fim);
    }

    @Test
    void vinculoEJornadaApenasAtualizamReplicas() {
        useCase().atualizarVinculo(ApuracaoFixture.vinculo());
        useCase().removerVinculo("v");
        useCase().atualizarJornada(ApuracaoFixture.jornada());
        useCase().removerJornada("j");

        verify(replicas).salvarVinculo(ApuracaoFixture.vinculo());
        verify(replicas).removerVinculo("v");
        verify(replicas).salvarJornada(ApuracaoFixture.jornada());
        verify(replicas).removerJornada("j");
        verifyNoInteractions(calcular);
    }

    @Test
    void vinculoEJornadaAlteradosDevemRecalcularSuasEscalas() {
        when(replicas.buscarVinculo(VINCULO_ID))
                .thenReturn(Optional.of(ApuracaoFixture.vinculo()))
                .thenReturn(Optional.of(new VinculoReplica(VINCULO_ID, D1, null)));
        when(replicas.buscarJornada("jornada-1"))
                .thenReturn(Optional.of(ApuracaoFixture.jornada()))
                .thenReturn(Optional.empty());
        when(replicas.buscarEscalasDoVinculo(VINCULO_ID)).thenReturn(List.of(escala(D5, D31)));
        when(replicas.buscarEscalasDaJornada("jornada-1")).thenReturn(List.of(escala(D10, null)));

        useCase().atualizarVinculo(ApuracaoFixture.vinculo());
        useCase().atualizarVinculo(ApuracaoFixture.vinculo());
        useCase().removerVinculo(VINCULO_ID);
        useCase().atualizarJornada(ApuracaoFixture.jornada());
        useCase().atualizarJornada(ApuracaoFixture.jornada());
        useCase().removerJornada("jornada-1");

        verify(calcular, times(2)).calcularPeriodo(VINCULO_ID, D5, D31);
        verify(calcular, times(2)).calcularPeriodo(VINCULO_ID, D10, null);
    }

    @Test
    void escalaRemovidaDeveRecalcularSeuPeriodo() {
        when(replicas.buscarEscala("e")).thenReturn(Optional.of(escala(D5, D31)));
        when(replicas.buscarEscala("x")).thenReturn(Optional.empty());

        useCase().removerEscala("e");
        useCase().removerEscala("x");

        verify(replicas).removerEscala("e");
        verify(replicas).removerEscala("x");
        verify(calcular).calcularPeriodo(VINCULO_ID, D5, D31);
    }

    @Test
    void escalaNovaDeveRecalcularSeuPeriodo() {
        when(replicas.buscarEscala("e")).thenReturn(Optional.empty());

        useCase().atualizarEscala(escala(D5, D31));

        verify(replicas).salvarEscala(escala(D5, D31));
        verify(calcular).calcularPeriodo(VINCULO_ID, D5, D31);
    }

    @Test
    void escalaAlteradaDeveRecalcularAUniaoDosPeriodos() {
        when(replicas.buscarEscala("e"))
                .thenReturn(Optional.of(escala(D5, D31)))
                .thenReturn(Optional.of(escala(D1, null)))
                .thenReturn(Optional.of(escala(D1, D10)));

        useCase().atualizarEscala(escala(D10, null));
        useCase().atualizarEscala(escala(D10, D31));
        useCase().atualizarEscala(escala(D5, D31));

        verify(calcular).calcularPeriodo(VINCULO_ID, D5, null);
        verify(calcular).calcularPeriodo(VINCULO_ID, D1, null);
        verify(calcular).calcularPeriodo(VINCULO_ID, D1, D31);
    }

    @Test
    void periodoAlteradoDeveRecalcularAUniaoDosPeriodos() {
        when(replicas.buscarPeriodo("p"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(periodo(D5, D31)));

        useCase().atualizarPeriodo(periodo(D10, D31));
        useCase().atualizarPeriodo(periodo(D1, D10));

        verify(replicas).salvarPeriodo(periodo(D1, D10));
        verify(calcular).calcularPeriodo(VINCULO_ID, D10, D31);
        verify(calcular).calcularPeriodo(VINCULO_ID, D1, D31);
    }

    @Test
    void periodoRemovidoDeveRecalcularOPeriodoAnterior() {
        when(replicas.buscarPeriodo("p")).thenReturn(Optional.of(periodo(D5, D10)));
        when(replicas.buscarPeriodo("x")).thenReturn(Optional.empty());

        useCase().removerPeriodo("p");
        useCase().removerPeriodo("x");

        verify(replicas).removerPeriodo("p");
        verify(replicas, never()).removerPeriodo("x");
        verify(calcular).calcularPeriodo(VINCULO_ID, D5, D10);
    }

    @Test
    void marcacoesDevemRecalcularODia() {
        MarcacaoReplica marcacao = new MarcacaoReplica("m", VINCULO_ID, LocalDateTime.of(2026, 1, 12, 8, 0));

        useCase().registrarMarcacao(marcacao);
        useCase().removerMarcacao(marcacao);

        verify(replicas).salvarMarcacao(marcacao);
        verify(replicas).removerMarcacao("m");
        verify(calcular, times(2)).calcular(VINCULO_ID, ApuracaoFixture.DATA);
    }
}
