package br.com.devsombrero.dfponto.srv.jornada.application.usecase;

import br.com.devsombrero.dfponto.srv.jornada.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada.AtualizarJornadaUseCase;
import br.com.devsombrero.dfponto.srv.jornada.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.jornada.domain.event.TipoEventoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.DiaJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarJornadaUseCaseTest {

    private static final String ID = JornadaFixture.ID;

    @Mock
    private JornadaPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private AtualizarJornadaUseCase useCase;

    private String tipoPublicado() {
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        return captor.getValue().tipo();
    }

    @Test
    void deveMesclarValidarEPublicar() {
        Jornada alteracao = new Jornada(null, 5, null);
        Jornada mesclada = JornadaFixture.jornadaSalva().mesclar(alteracao);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(JornadaFixture.jornadaSalva()));
        when(persistence.existePorDescricao(JornadaFixture.DESCRICAO, ID)).thenReturn(false);
        when(persistence.atualizar(ID, mesclada)).thenReturn(mesclada);

        assertThat(useCase.atualizar(ID, alteracao).toleranciaMinutos()).isEqualTo(5);
        assertThat(tipoPublicado()).isEqualTo(TipoEventoJornada.JORNADA_ATUALIZADA);
    }

    @Test
    void nulaOuInexistenteDevemSerRecusadas() {
        assertThatThrownBy(() -> useCase.atualizar(ID, null)).isInstanceOf(RequisicaoInvalidaException.class);
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.atualizar("x", new Jornada("Y", null, null)))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Jornada não encontrada: x");
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void semanaInvalidaOuDescricaoDeOutraJornadaDevemLancar422() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(JornadaFixture.jornadaSalva()));
        Jornada semanaLonga = new Jornada(null, null, JornadaFixture.semanaCom(DayOfWeek.SATURDAY,
                JornadaFixture.diaUtil(DayOfWeek.SATURDAY)));
        assertThatThrownBy(() -> useCase.atualizar(ID, semanaLonga))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A carga semanal não pode passar de 44 horas (2640 minutos)");

        when(persistence.existePorDescricao("Outra", ID)).thenReturn(true);
        assertThatThrownBy(() -> useCase.atualizar(ID, new Jornada("Outra", null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe outra jornada cadastrada com a descrição: Outra");
        verify(persistence, never()).atualizar(any(), any());
        verifyNoInteractions(eventoOutputPort);
        assertThat(DiaJornada.deFolga(DayOfWeek.SUNDAY).folga()).isTrue();
    }
}
