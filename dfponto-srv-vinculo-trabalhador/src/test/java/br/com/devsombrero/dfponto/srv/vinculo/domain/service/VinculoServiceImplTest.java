package br.com.devsombrero.dfponto.srv.vinculo.domain.service;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.ApagarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.AtualizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.BuscarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.BuscarVinculoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.CadastrarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.DesligarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VinculoServiceImplTest {

    private static final String ID = VinculoFixture.ID;

    @Mock
    private CadastrarVinculoInputPort cadastrar;
    @Mock
    private BuscarVinculoInputPort buscar;
    @Mock
    private BuscarVinculoPaginadoInputPort buscarPaginado;
    @Mock
    private AtualizarVinculoInputPort atualizar;
    @Mock
    private DesligarVinculoInputPort desligar;
    @Mock
    private ApagarVinculoInputPort apagar;

    @InjectMocks
    private VinculoServiceImpl service;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        RetornoVinculo retorno = VinculoFixture.retornoVinculo();
        Vinculo vinculo = VinculoFixture.vinculoNovo();
        Paginado<RetornoVinculo> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        LocalDate demissao = LocalDate.of(2026, 6, 1);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(pagina);
        when(cadastrar.cadastrar(vinculo)).thenReturn(retorno);
        when(buscar.buscarPorId(ID)).thenReturn(retorno);
        when(buscar.buscarPorTrabalhadorId("t")).thenReturn(List.of(retorno));
        when(atualizar.atualizar(ID, vinculo)).thenReturn(retorno);
        when(desligar.desligar(ID, demissao, "m")).thenReturn(retorno);

        assertThat(service.buscarPaginado(10, 0)).isEqualTo(pagina);
        assertThat(service.cadastrar(vinculo)).isEqualTo(retorno);
        assertThat(service.buscarPorId(ID)).isEqualTo(retorno);
        assertThat(service.buscarPorTrabalhadorId("t")).containsExactly(retorno);
        assertThat(service.atualizar(ID, vinculo)).isEqualTo(retorno);
        assertThat(service.desligar(ID, demissao, "m")).isEqualTo(retorno);
        service.apagar(ID);
        verify(apagar).apagar(ID);
    }
}
