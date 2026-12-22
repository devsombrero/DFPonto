package br.com.devsombrero.dfponto.srv.escala.domain.service;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.ApagarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.AtualizarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.BuscarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.BuscarEscalaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.CadastrarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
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
class EscalaServiceImplTest {

    @Mock private CadastrarEscalaInputPort cadastrar;
    @Mock private BuscarEscalaInputPort buscar;
    @Mock private BuscarEscalaPaginadoInputPort buscarPaginado;
    @Mock private AtualizarEscalaInputPort atualizar;
    @Mock private ApagarEscalaInputPort apagar;

    @InjectMocks
    private EscalaServiceImpl service;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        RetornoEscala retorno = EscalaFixture.retornoEscala();
        Escala escala = EscalaFixture.escalaNova();
        LocalDate data = LocalDate.parse("2026-02-01");
        Paginado<RetornoEscala> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(pagina);
        when(cadastrar.cadastrar(escala)).thenReturn(retorno);
        when(buscar.buscarPorId("1")).thenReturn(retorno);
        when(buscar.buscarPorVinculoId("v")).thenReturn(List.of(retorno));
        when(buscar.buscarVigente("v", data)).thenReturn(retorno);
        when(atualizar.atualizar("1", escala)).thenReturn(retorno);

        assertThat(service.buscarPaginado(10, 0)).isEqualTo(pagina);
        assertThat(service.cadastrar(escala)).isEqualTo(retorno);
        assertThat(service.buscarPorId("1")).isEqualTo(retorno);
        assertThat(service.buscarPorVinculoId("v")).containsExactly(retorno);
        assertThat(service.buscarVigente("v", data)).isEqualTo(retorno);
        assertThat(service.atualizar("1", escala)).isEqualTo(retorno);
        service.apagar("1");
        verify(apagar).apagar("1");
    }
}
