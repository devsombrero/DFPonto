package br.com.devsombrero.dfponto.srv.jornada.application.usecase;

import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada.BuscarJornadaUseCase;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarJornadaUseCaseTest {

    private static final String ID = JornadaFixture.ID;
    private static final String DESCRICAO = JornadaFixture.DESCRICAO;

    @Mock
    private JornadaPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarJornadaUseCase useCase;

    @Test
    void buscarPorIdDeveRetornarJornada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(JornadaFixture.jornadaSalva()));

        assertThat(useCase.buscarPorId(ID)).isEqualTo(JornadaFixture.retornoJornada());
    }

    @Test
    void buscarPorIdDeveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorId(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Jornada não encontrada: " + ID);
        verify(logger).warn(BuscarJornadaUseCase.class, "Jornada não encontrada: " + ID);
    }

    @Test
    void buscarPorDescricaoDeveRetornarJornada() {
        when(persistence.buscarPorDescricao(DESCRICAO)).thenReturn(Optional.of(JornadaFixture.jornadaSalva()));

        assertThat(useCase.buscarPorDescricao(DESCRICAO)).isEqualTo(JornadaFixture.retornoJornada());
    }

    @Test
    void buscarPorDescricaoDeveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorDescricao(DESCRICAO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorDescricao(DESCRICAO))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Jornada não encontrada com a descrição: " + DESCRICAO);
    }
}
