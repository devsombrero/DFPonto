package br.com.devsombrero.dfponto.srv.empresa.application.usecase;

import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa.BuscarEmpresaUseCase;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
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
class BuscarEmpresaUseCaseTest {

    private static final String ID = EmpresaFixture.ID;
    private static final String CNPJ = EmpresaFixture.CNPJ;

    @Mock
    private EmpresaPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarEmpresaUseCase useCase;

    @Test
    void buscarPorIdDeveRetornarEmpresa() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EmpresaFixture.empresaSalva()));

        assertThat(useCase.buscarPorId(ID)).isEqualTo(EmpresaFixture.retornoEmpresa());
    }

    @Test
    void buscarPorIdDeveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorId(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Empresa não encontrada: " + ID);
        verify(logger).warn(BuscarEmpresaUseCase.class, "Empresa não encontrada: " + ID);
    }

    @Test
    void buscarPorCnpjDeveRetornarEmpresa() {
        when(persistence.buscarPorCnpj(CNPJ)).thenReturn(Optional.of(EmpresaFixture.empresaSalva()));

        assertThat(useCase.buscarPorCnpj(CNPJ)).isEqualTo(EmpresaFixture.retornoEmpresa());
    }

    @Test
    void buscarPorCnpjDeveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorCnpj(CNPJ)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorCnpj(CNPJ))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Empresa não encontrada com o CNPJ: " + CNPJ);
    }
}
