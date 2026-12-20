package br.com.devsombrero.dfponto.srv.departamento.application.usecase;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento.BuscarDepartamentoPaginadoUseCase;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarDepartamentoPaginadoUseCaseTest {

    private static final String MENSAGEM =
            "O tamanho da página deve ser maior que zero e a página não pode ser negativa.";

    @Mock
    private DepartamentoPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarDepartamentoPaginadoUseCase useCase;

    @Test
    void semStatusDeveBuscarTodosEConverter() {
        when(persistence.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(DepartamentoFixture.departamentoSalvo()), 0, 10, 1, 1L));

        Paginado<RetornoDepartamento> resultado = useCase.buscarPaginado(10, 0, null);

        assertThat(resultado.conteudo()).containsExactly(DepartamentoFixture.retornoDepartamento());
        assertThat(resultado.totalElementos()).isEqualTo(1L);
        verify(persistence, never()).buscarPaginadoPorStatus(org.mockito.ArgumentMatchers.any(), anyInt(), anyInt());
    }

    @Test
    void comStatusDeveFiltrar() {
        when(persistence.buscarPaginadoPorStatus(StatusDepartamento.ATIVO, 10, 0))
                .thenReturn(new Paginado<>(List.of(DepartamentoFixture.departamentoSalvo()), 0, 10, 1, 1L));

        Paginado<RetornoDepartamento> resultado = useCase.buscarPaginado(10, 0, StatusDepartamento.ATIVO);

        assertThat(resultado.conteudo()).containsExactly(DepartamentoFixture.retornoDepartamento());
        verify(persistence, never()).buscarPaginado(anyInt(), anyInt());
    }

    @Test
    void deveRecusarTamanhoDePaginaInvalido() {
        assertThatThrownBy(() -> useCase.buscarPaginado(0, 0, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage(MENSAGEM);

        verifyNoInteractions(persistence);
    }

    @Test
    void deveRecusarPaginaNegativa() {
        assertThatThrownBy(() -> useCase.buscarPaginado(10, -1, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage(MENSAGEM);

        verifyNoInteractions(persistence);
    }
}
