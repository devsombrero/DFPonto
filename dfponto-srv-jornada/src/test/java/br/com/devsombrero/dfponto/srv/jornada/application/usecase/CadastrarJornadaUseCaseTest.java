package br.com.devsombrero.dfponto.srv.jornada.application.usecase;

import br.com.devsombrero.dfponto.srv.jornada.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada.CadastrarJornadaUseCase;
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
class CadastrarJornadaUseCaseTest {

    private static final String ID = JornadaFixture.ID;

    @Mock
    private JornadaPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CadastrarJornadaUseCase useCase;

    private String tipoPublicado() {
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        return captor.getValue().tipo();
    }

    @Test
    void deveCadastrarEPublicar() {
        when(persistence.existePorDescricao(JornadaFixture.DESCRICAO, null)).thenReturn(false);
        when(persistence.salvar(JornadaFixture.jornadaNova())).thenReturn(JornadaFixture.jornadaSalva());

        assertThat(useCase.cadastrar(JornadaFixture.jornadaNova())).isEqualTo(JornadaFixture.retornoJornada());
        assertThat(tipoPublicado()).isEqualTo(TipoEventoJornada.JORNADA_CRIADA);
        verify(logger).info(CadastrarJornadaUseCase.class, "Jornada cadastrada com sucesso");
    }

    @Test
    void nulaDeveLancar400() {
        assertThatThrownBy(() -> useCase.cadastrar(null)).isInstanceOf(RequisicaoInvalidaException.class);
        verifyNoInteractions(persistence, eventoOutputPort);
    }

    @Test
    void regraDaClTOuDescricaoDuplicadaDevemLancar422() {
        Jornada semFolga = new Jornada("X", 0, JornadaFixture.semanaCom(DayOfWeek.SUNDAY,
                JornadaFixture.dia(DayOfWeek.SUNDAY, "08:00", null, null, "09:00")));
        assertThatThrownBy(() -> useCase.cadastrar(semFolga))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A jornada deve ter ao menos um dia de folga (DSR)");
        verifyNoInteractions(persistence);

        when(persistence.existePorDescricao(JornadaFixture.DESCRICAO, null)).thenReturn(true);
        assertThatThrownBy(() -> useCase.cadastrar(JornadaFixture.jornadaNova()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe uma jornada cadastrada com a descrição: Comercial 44h");
        verify(persistence, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }
}
