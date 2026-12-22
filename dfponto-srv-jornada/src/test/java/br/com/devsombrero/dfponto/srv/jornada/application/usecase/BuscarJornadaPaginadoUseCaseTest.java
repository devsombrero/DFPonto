package br.com.devsombrero.dfponto.srv.jornada.application.usecase;

import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada.BuscarJornadaPaginadoUseCase;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarJornadaPaginadoUseCaseTest {

    private static final String MENSAGEM =
            "O tamanho da página deve ser maior que zero e a página não pode ser negativa.";

    @Mock
    private JornadaPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarJornadaPaginadoUseCase useCase;

    @Test
    void deveBuscarPaginadoEConverter() {
        when(persistence.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(JornadaFixture.jornadaSalva()), 0, 10, 1, 1L));

        Paginado<RetornoJornada> resultado = useCase.buscarPaginado(10, 0);

        assertThat(resultado.conteudo()).containsExactly(JornadaFixture.retornoJornada());
        assertThat(resultado.totalElementos()).isEqualTo(1L);
    }

    @Test
    void deveRecusarTamanhoDePaginaInvalido() {
        assertThatThrownBy(() -> useCase.buscarPaginado(0, 0))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage(MENSAGEM);

        verifyNoInteractions(persistence);
    }

    @Test
    void deveRecusarPaginaNegativa() {
        assertThatThrownBy(() -> useCase.buscarPaginado(10, -1))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage(MENSAGEM);

        verifyNoInteractions(persistence);
    }
}
