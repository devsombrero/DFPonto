package br.com.devsombrero.dfponto.srv.jornada.domain.service;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.ApagarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.AtualizarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.BuscarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.BuscarJornadaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.CadastrarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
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
class JornadaServiceImplTest {

    @Mock
    private CadastrarJornadaInputPort cadastrar;
    @Mock
    private BuscarJornadaInputPort buscar;
    @Mock
    private BuscarJornadaPaginadoInputPort buscarPaginado;
    @Mock
    private AtualizarJornadaInputPort atualizar;
    @Mock
    private ApagarJornadaInputPort apagar;

    @InjectMocks
    private JornadaServiceImpl service;

    private final RetornoJornada retorno = JornadaFixture.retornoJornada();
    private final Jornada jornada = JornadaFixture.jornadaNova();

    @Test
    void buscarPaginadoDeveDelegar() {
        Paginado<RetornoJornada> paginado = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscarPaginado.buscarPaginado(10, 0)).thenReturn(paginado);

        assertThat(service.buscarPaginado(10, 0)).isEqualTo(paginado);
    }

    @Test
    void cadastrarDeveDelegar() {
        when(cadastrar.cadastrar(jornada)).thenReturn(retorno);

        assertThat(service.cadastrar(jornada)).isEqualTo(retorno);
    }

    @Test
    void buscarPorIdDeveDelegar() {
        when(buscar.buscarPorId(JornadaFixture.ID)).thenReturn(retorno);

        assertThat(service.buscarPorId(JornadaFixture.ID)).isEqualTo(retorno);
    }

    @Test
    void buscarPorDescricaoDeveDelegar() {
        when(buscar.buscarPorDescricao(JornadaFixture.DESCRICAO)).thenReturn(retorno);

        assertThat(service.buscarPorDescricao(JornadaFixture.DESCRICAO)).isEqualTo(retorno);
    }

    @Test
    void atualizarDeveDelegar() {
        when(atualizar.atualizar(JornadaFixture.ID, jornada)).thenReturn(retorno);

        assertThat(service.atualizar(JornadaFixture.ID, jornada)).isEqualTo(retorno);
    }

    @Test
    void apagarDeveDelegar() {
        service.apagar(JornadaFixture.ID);

        verify(apagar).apagar(JornadaFixture.ID);
    }
}
