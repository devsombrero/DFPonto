package br.com.devsombrero.dfponto.srv.departamento.application.usecase;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento.BuscarDepartamentoUseCase;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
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
class BuscarDepartamentoUseCaseTest {

    private static final String ID = DepartamentoFixture.ID;

    @Mock
    private DepartamentoPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarDepartamentoUseCase useCase;

    @Test
    void buscarPorIdDeveRetornarDepartamento() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(DepartamentoFixture.departamentoSalvo()));

        assertThat(useCase.buscarPorId(ID)).isEqualTo(DepartamentoFixture.retornoDepartamento());
    }

    @Test
    void buscarPorIdDeveLancarQuandoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorId(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Departamento não encontrado: " + ID);
        verify(logger).warn(BuscarDepartamentoUseCase.class, "Departamento não encontrado: " + ID);
    }

    @Test
    void buscarPorCodigoDeveRetornarDepartamento() {
        when(persistence.buscarPorCodigo("TI01")).thenReturn(Optional.of(DepartamentoFixture.departamentoSalvo()));

        assertThat(useCase.buscarPorCodigo("TI01")).isEqualTo(DepartamentoFixture.retornoDepartamento());
    }

    @Test
    void buscarPorCodigoDeveLancarQuandoNaoEncontrado() {
        when(persistence.buscarPorCodigo("XX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorCodigo("XX"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Departamento não encontrado com o código: XX");
    }
}
