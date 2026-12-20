package br.com.devsombrero.dfponto.srv.cargo.domain.service;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.ApagarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.AtualizarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.BuscarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.BuscarCargoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.CadastrarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CargoServiceImplTest {

    @Mock
    private CadastrarCargoInputPort cadastrar;
    @Mock
    private BuscarCargoInputPort buscar;
    @Mock
    private BuscarCargoPaginadoInputPort buscarPaginado;
    @Mock
    private AtualizarCargoInputPort atualizar;
    @Mock
    private ApagarCargoInputPort apagar;

    @InjectMocks
    private CargoServiceImpl service;

    private final RetornoCargo retorno = CargoFixture.retornoCargo();
    private final Cargo cargo = CargoFixture.cargoNovo();

    @Test
    void buscarPaginadoDeveDelegar() {
        Paginado<RetornoCargo> paginado = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0, StatusCargo.ATIVO)).thenReturn(paginado);

        assertThat(service.buscarPaginado(10, 0, StatusCargo.ATIVO)).isEqualTo(paginado);
    }

    @Test
    void cadastrarDeveDelegar() {
        when(cadastrar.cadastrar(cargo)).thenReturn(retorno);

        assertThat(service.cadastrar(cargo)).isEqualTo(retorno);
    }

    @Test
    void buscarPorIdDeveDelegar() {
        when(buscar.buscarPorId(CargoFixture.ID)).thenReturn(retorno);

        assertThat(service.buscarPorId(CargoFixture.ID)).isEqualTo(retorno);
    }

    @Test
    void atualizarDeveDelegar() {
        when(atualizar.atualizar(CargoFixture.ID, cargo)).thenReturn(retorno);

        assertThat(service.atualizar(CargoFixture.ID, cargo)).isEqualTo(retorno);
    }

    @Test
    void apagarDeveDelegar() {
        service.apagar(CargoFixture.ID);

        verify(apagar).apagar(CargoFixture.ID);
    }
}
