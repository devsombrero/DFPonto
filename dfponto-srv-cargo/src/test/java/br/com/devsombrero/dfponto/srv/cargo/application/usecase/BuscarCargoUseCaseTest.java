package br.com.devsombrero.dfponto.srv.cargo.application.usecase;

import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo.BuscarCargoUseCase;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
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
class BuscarCargoUseCaseTest {

    private static final String ID = CargoFixture.ID;

    @Mock
    private CargoPersistenceOutputPort persistence;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private BuscarCargoUseCase useCase;

    @Test
    void buscarPorIdDeveRetornarCargo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(CargoFixture.cargoSalvo()));

        assertThat(useCase.buscarPorId(ID)).isEqualTo(CargoFixture.retornoCargo());
    }

    @Test
    void buscarPorIdDeveLancarQuandoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.buscarPorId(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Cargo não encontrado: " + ID);
        verify(logger).warn(BuscarCargoUseCase.class, "Cargo não encontrado: " + ID);
    }
}
