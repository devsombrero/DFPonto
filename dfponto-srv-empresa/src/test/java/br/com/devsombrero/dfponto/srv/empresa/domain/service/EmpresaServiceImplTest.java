package br.com.devsombrero.dfponto.srv.empresa.domain.service;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.ApagarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.AtualizarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.BuscarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.BuscarEmpresaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.CadastrarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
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
class EmpresaServiceImplTest {

    @Mock
    private CadastrarEmpresaInputPort cadastrar;
    @Mock
    private BuscarEmpresaInputPort buscar;
    @Mock
    private BuscarEmpresaPaginadoInputPort buscarPaginado;
    @Mock
    private AtualizarEmpresaInputPort atualizar;
    @Mock
    private ApagarEmpresaInputPort apagar;

    @InjectMocks
    private EmpresaServiceImpl service;

    private final RetornoEmpresa retorno = EmpresaFixture.retornoEmpresa();
    private final Empresa empresa = EmpresaFixture.empresaNova();

    @Test
    void buscarPaginadoDeveDelegar() {
        Paginado<RetornoEmpresa> paginado = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(paginado);

        assertThat(service.buscarPaginado(10, 0)).isEqualTo(paginado);
    }

    @Test
    void cadastrarDeveDelegar() {
        when(cadastrar.cadastrar(empresa)).thenReturn(retorno);

        assertThat(service.cadastrar(empresa)).isEqualTo(retorno);
    }

    @Test
    void buscarPorIdDeveDelegar() {
        when(buscar.buscarPorId(EmpresaFixture.ID)).thenReturn(retorno);

        assertThat(service.buscarPorId(EmpresaFixture.ID)).isEqualTo(retorno);
    }

    @Test
    void buscarPorCnpjDeveDelegar() {
        when(buscar.buscarPorCnpj(EmpresaFixture.CNPJ)).thenReturn(retorno);

        assertThat(service.buscarPorCnpj(EmpresaFixture.CNPJ)).isEqualTo(retorno);
    }

    @Test
    void atualizarDeveDelegar() {
        when(atualizar.atualizar(EmpresaFixture.ID, empresa)).thenReturn(retorno);

        assertThat(service.atualizar(EmpresaFixture.ID, empresa)).isEqualTo(retorno);
    }

    @Test
    void apagarDeveDelegar() {
        service.apagar(EmpresaFixture.ID);

        verify(apagar).apagar(EmpresaFixture.ID);
    }
}
