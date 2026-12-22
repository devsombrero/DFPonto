package br.com.devsombrero.dfponto.srv.apuracao.application.usecase;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao.ApuracaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.usecase.apuracao.CalcularApuracaoUseCase;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.apuracao.domain.event.TipoEventoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.HOJE;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalcularApuracaoUseCaseTest {

    @Mock private ReplicaPersistenceOutputPort replicas;
    @Mock private ApuracaoPersistenceOutputPort persistence;
    @Mock private EventoOutputPort evento;
    @Mock private LoggerOutputPort logger;

    private CalcularApuracaoUseCase useCase() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(ApuracaoFixture.AGORA.atZone(zona).toInstant(), zona);
        return new CalcularApuracaoUseCase(replicas, persistence, evento, clock, logger);
    }

    private void cenarioCompleto() {
        when(replicas.buscarVinculo(VINCULO_ID)).thenReturn(Optional.of(ApuracaoFixture.vinculo()));
        when(replicas.buscarEscalaVigente(VINCULO_ID, DATA)).thenReturn(Optional.of(ApuracaoFixture.escala()));
        when(replicas.buscarJornada(ApuracaoFixture.JORNADA_ID)).thenReturn(Optional.of(ApuracaoFixture.jornada()));
        when(persistence.salvar(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void calcularDeveSalvarEPublicar() {
        cenarioCompleto();
        when(replicas.buscarMarcacoes(VINCULO_ID, DATA))
                .thenReturn(ApuracaoFixture.horarios("08:00", "12:00", "13:00", "17:00"));

        assertThat(useCase().calcular(VINCULO_ID, DATA)).contains(ApuracaoFixture.retornoApuracao());

        verify(replicas).existePeriodo(VINCULO_ID, TipoPeriodo.FERIAS, DATA);
        verify(replicas).existePeriodo(VINCULO_ID, TipoPeriodo.AFASTAMENTO, DATA);
        ArgumentCaptor<Evento<?>> publicado = ArgumentCaptor.forClass(Evento.class);
        verify(evento).publicar(publicado.capture());
        assertThat(publicado.getValue().tipo()).isEqualTo(TipoEventoApuracao.APURACAO_CALCULADA);
        assertThat(publicado.getValue().id()).isEqualTo(ApuracaoFixture.ID);
    }

    @Test
    void calcularDiaDeveApurarTodosOsVinculos() {
        cenarioCompleto();
        when(replicas.listarVinculos()).thenReturn(List.of(VINCULO_ID, "sem"));
        when(replicas.buscarVinculo("sem")).thenReturn(Optional.empty());

        assertThat(useCase().calcularDia(DATA)).singleElement()
                .satisfies(retorno -> assertThat(retorno.vinculoId()).isEqualTo(VINCULO_ID));
    }

    @Test
    void dataFuturaNaoDeveSerApurada() {
        assertThat(useCase().calcular(VINCULO_ID, HOJE.plusDays(1))).isEmpty();
        verifyNoInteractions(replicas, persistence, evento);
    }

    @Test
    void diasSemContratoOuEscalaNaoDevemSerApurados() {
        when(replicas.buscarVinculo("sem")).thenReturn(Optional.empty());
        when(replicas.buscarVinculo("demitido"))
                .thenReturn(Optional.of(new VinculoReplica("demitido", ApuracaoFixture.ADMISSAO, DATA.minusDays(1))));
        when(replicas.buscarVinculo(VINCULO_ID)).thenReturn(Optional.of(ApuracaoFixture.vinculo()));
        when(replicas.buscarEscalaVigente(VINCULO_ID, DATA)).thenReturn(Optional.empty());
        when(replicas.buscarEscalaVigente(VINCULO_ID, DATA.plusDays(1))).thenReturn(Optional.of(ApuracaoFixture.escala()));
        when(replicas.buscarJornada(ApuracaoFixture.JORNADA_ID))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new JornadaReplica(ApuracaoFixture.JORNADA_ID, 5, List.of())));

        assertThat(useCase().calcular("sem", DATA)).isEmpty();
        assertThat(useCase().calcular("demitido", DATA)).isEmpty();
        assertThat(useCase().calcular(VINCULO_ID, DATA)).isEmpty();
        assertThat(useCase().calcular(VINCULO_ID, DATA.plusDays(1))).isEmpty();
        assertThat(useCase().calcular(VINCULO_ID, DATA.plusDays(1))).isEmpty();
        verify(persistence, never()).remover(any());
        verifyNoInteractions(evento);
    }

    @Test
    void diaQuePerdeuAEscalaDeveTerAApuracaoRemovida() {
        when(replicas.buscarVinculo(VINCULO_ID)).thenReturn(Optional.of(ApuracaoFixture.vinculo()));
        when(replicas.buscarEscalaVigente(VINCULO_ID, DATA)).thenReturn(Optional.empty());
        when(persistence.buscarPorId(ApuracaoFixture.ID)).thenReturn(Optional.of(ApuracaoFixture.apuracao()));

        assertThat(useCase().calcular(VINCULO_ID, DATA)).isEmpty();

        verify(persistence).remover(ApuracaoFixture.ID);
        ArgumentCaptor<Evento<?>> publicado = ArgumentCaptor.forClass(Evento.class);
        verify(evento).publicar(publicado.capture());
        assertThat(publicado.getValue().tipo()).isEqualTo(TipoEventoApuracao.APURACAO_REMOVIDA);
        assertThat(publicado.getValue().dados()).isEqualTo(ApuracaoFixture.retornoApuracao());
    }

    @Test
    void calcularPeriodoDeveLimitarAoDiaAtual() {
        cenarioCompleto();

        assertThat(useCase().calcularPeriodo(VINCULO_ID, DATA, DATA)).hasSize(1);

        when(replicas.buscarVinculo("outro")).thenReturn(Optional.empty());
        assertThat(useCase().calcularPeriodo("outro", HOJE.minusDays(1), null)).isEmpty();
        assertThat(useCase().calcularPeriodo("outro", HOJE, HOJE.plusDays(5))).isEmpty();
        verify(replicas, times(3)).buscarVinculo("outro");
    }

    @Test
    void calcularPeriodoInvertidoNaoDeveApurar() {
        assertThat(useCase().calcularPeriodo(VINCULO_ID, DATA, LocalDate.of(2026, 1, 1))).isEmpty();
        verifyNoInteractions(replicas);
    }
}
