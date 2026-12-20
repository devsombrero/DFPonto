package br.com.devsombrero.dfponto.srv.departamento.domain.service;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.ApagarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.AtualizarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.BuscarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.BuscarDepartamentoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.CadastrarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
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
class DepartamentoServiceImplTest {

    @Mock
    private CadastrarDepartamentoInputPort cadastrar;
    @Mock
    private BuscarDepartamentoInputPort buscar;
    @Mock
    private BuscarDepartamentoPaginadoInputPort buscarPaginado;
    @Mock
    private AtualizarDepartamentoInputPort atualizar;
    @Mock
    private ApagarDepartamentoInputPort apagar;

    @InjectMocks
    private DepartamentoServiceImpl service;

    private final RetornoDepartamento retorno = DepartamentoFixture.retornoDepartamento();
    private final Departamento departamento = DepartamentoFixture.departamentoNovo();

    @Test
    void buscarPaginadoDeveDelegar() {
        Paginado<RetornoDepartamento> paginado = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0, StatusDepartamento.ATIVO)).thenReturn(paginado);

        assertThat(service.buscarPaginado(10, 0, StatusDepartamento.ATIVO)).isEqualTo(paginado);
    }

    @Test
    void cadastrarDeveDelegar() {
        when(cadastrar.cadastrar(departamento)).thenReturn(retorno);

        assertThat(service.cadastrar(departamento)).isEqualTo(retorno);
    }

    @Test
    void buscarPorIdDeveDelegar() {
        when(buscar.buscarPorId(DepartamentoFixture.ID)).thenReturn(retorno);

        assertThat(service.buscarPorId(DepartamentoFixture.ID)).isEqualTo(retorno);
    }

    @Test
    void buscarPorCodigoDeveDelegar() {
        when(buscar.buscarPorCodigo("TI01")).thenReturn(retorno);

        assertThat(service.buscarPorCodigo("TI01")).isEqualTo(retorno);
    }

    @Test
    void atualizarDeveDelegar() {
        when(atualizar.atualizar(DepartamentoFixture.ID, departamento)).thenReturn(retorno);

        assertThat(service.atualizar(DepartamentoFixture.ID, departamento)).isEqualTo(retorno);
    }

    @Test
    void apagarDeveDelegar() {
        service.apagar(DepartamentoFixture.ID);

        verify(apagar).apagar(DepartamentoFixture.ID);
    }
}
