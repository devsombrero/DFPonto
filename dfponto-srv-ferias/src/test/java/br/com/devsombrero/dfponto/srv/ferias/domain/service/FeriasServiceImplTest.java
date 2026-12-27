package br.com.devsombrero.dfponto.srv.ferias.domain.service;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.CancelarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.AtualizarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.BuscarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.BuscarFeriasPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.CadastrarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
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
class FeriasServiceImplTest {

    @Mock private CadastrarFeriasInputPort cadastrar;
    @Mock private BuscarFeriasInputPort buscar;
    @Mock private BuscarFeriasPaginadoInputPort buscarPaginado;
    @Mock private AtualizarFeriasInputPort atualizar;
    @Mock private CancelarFeriasInputPort cancelar;

    @InjectMocks
    private FeriasServiceImpl service;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        RetornoFerias retorno = FeriasFixture.retornoFerias();
        Ferias ferias = FeriasFixture.feriasNovas();
        Paginado<RetornoFerias> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(pagina);
        when(cadastrar.cadastrar(ferias)).thenReturn(retorno);
        when(buscar.buscarPorId("1")).thenReturn(retorno);
        when(buscar.buscarPorVinculoId("v")).thenReturn(List.of(retorno));
        when(cancelar.cancelar("1", "m")).thenReturn(retorno);
        when(atualizar.atualizar("1", ferias)).thenReturn(retorno);

        assertThat(service.buscarPaginado(10, 0)).isEqualTo(pagina);
        assertThat(service.cadastrar(ferias)).isEqualTo(retorno);
        assertThat(service.buscarPorId("1")).isEqualTo(retorno);
        assertThat(service.buscarPorVinculoId("v")).containsExactly(retorno);
        assertThat(service.atualizar("1", ferias)).isEqualTo(retorno);
        assertThat(service.cancelar("1", "m")).isEqualTo(retorno);
    }
}
