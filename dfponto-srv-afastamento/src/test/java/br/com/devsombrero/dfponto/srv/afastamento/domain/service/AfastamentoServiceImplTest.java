package br.com.devsombrero.dfponto.srv.afastamento.domain.service;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.CancelarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.AtualizarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.BuscarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.BuscarAfastamentoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.CadastrarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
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
class AfastamentoServiceImplTest {

    @Mock private CadastrarAfastamentoInputPort cadastrar;
    @Mock private BuscarAfastamentoInputPort buscar;
    @Mock private BuscarAfastamentoPaginadoInputPort buscarPaginado;
    @Mock private AtualizarAfastamentoInputPort atualizar;
    @Mock private CancelarAfastamentoInputPort cancelar;

    @InjectMocks
    private AfastamentoServiceImpl service;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        RetornoAfastamento retorno = AfastamentoFixture.retornoAfastamento();
        Afastamento afastamento = AfastamentoFixture.afastamentoNovo();
        Paginado<RetornoAfastamento> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(pagina);
        when(cadastrar.cadastrar(afastamento)).thenReturn(retorno);
        when(buscar.buscarPorId("1")).thenReturn(retorno);
        when(buscar.buscarPorVinculoId("v")).thenReturn(List.of(retorno));
        when(cancelar.cancelar("1", "m")).thenReturn(retorno);
        when(atualizar.atualizar("1", afastamento)).thenReturn(retorno);

        assertThat(service.buscarPaginado(10, 0)).isEqualTo(pagina);
        assertThat(service.cadastrar(afastamento)).isEqualTo(retorno);
        assertThat(service.buscarPorId("1")).isEqualTo(retorno);
        assertThat(service.buscarPorVinculoId("v")).containsExactly(retorno);
        assertThat(service.atualizar("1", afastamento)).isEqualTo(retorno);
        assertThat(service.cancelar("1", "m")).isEqualTo(retorno);
    }
}
