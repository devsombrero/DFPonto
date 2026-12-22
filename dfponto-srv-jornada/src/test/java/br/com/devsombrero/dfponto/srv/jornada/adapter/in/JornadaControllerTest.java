package br.com.devsombrero.dfponto.srv.jornada.adapter.in;

import br.com.devsombrero.dfponto.srv.jornada.adapter.in.rest.jornada.JornadaController;
import br.com.devsombrero.dfponto.srv.jornada.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.jornada.domain.service.JornadaService;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.springframework.dao.DuplicateKeyException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JornadaController.class)
class JornadaControllerTest {

    private static final String URL = "/api/v1/jornadas";
    private static final String ID = JornadaFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JornadaService jornadaService;

    private final RetornoJornada retorno = JornadaFixture.retornoJornada();

    @Test
    void buscarPaginadoDeveUsarValoresPadrao() throws Exception {
        when(jornadaService.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(retorno), 0, 10, 1, 1L));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.conteudo[0].descricao").value(JornadaFixture.DESCRICAO));
    }

    @Test
    void buscarPaginadoComParametroInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("tamanhoPagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': abc"));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void buscarPaginadoComRegraInvalidaDeveRetornar400() throws Exception {
        when(jornadaService.buscarPaginado(0, 0))
                .thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetros inválidos"));
    }

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(jornadaService.cadastrar(any())).thenReturn(retorno);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.cargaSemanalMinutos").value(2640))
                .andExpect(jsonPath("$.dias[0].entrada").value("08:00"));

        ArgumentCaptor<Jornada> captor = ArgumentCaptor.forClass(Jornada.class);
        verify(jornadaService).cadastrar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(JornadaFixture.jornadaNova());
    }

    @Test
    void cadastrarComCamposInvalidosDeveRetornar400ComDetalhes() throws Exception {
        String body = """
                {
                  "descricao": "",
                  "toleranciaMinutos": 11,
                  "dias": [{"folga": null}]
                }
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.path").value(URL))
                .andExpect(jsonPath("$.detalhes", hasSize(5)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "descricao: Descrição é obrigatória",
                        "toleranciaMinutos: Tolerância não pode passar de 10 minutos",
                        "dias: Informe os 7 dias da semana",
                        "dias[0].diaSemana: Dia da semana é obrigatório",
                        "dias[0].folga: Informe se o dia é de folga"
                )));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void diaNuloDeveRetornar400() throws Exception {
        mockMvc.perform(patch(URL + "/{id}", "x")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dias\": [null]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasItem(containsString("Dia da semana não pode ser nulo"))));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void cadastrarComJsonMalformadoDeveRetornar400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void cadastrarDuplicadoDeveRetornar422() throws Exception {
        when(jornadaService.cadastrar(any()))
                .thenThrow(new EntidadeUnprocessableException("Já existe uma jornada cadastrada com a descrição: X"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem").value("Já existe uma jornada cadastrada com a descrição: X"));
    }

    @Test
    void buscarPorIdDeveRetornarJornada() throws Exception {
        when(jornadaService.buscarPorId(ID)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value(JornadaFixture.DESCRICAO))
                .andExpect(jsonPath("$.dias", hasSize(7)));
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404() throws Exception {
        when(jornadaService.buscarPorId("x"))
                .thenThrow(new EntidadeNotFoundException("Jornada não encontrada: x"));

        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value("Jornada não encontrada: x"))
                .andExpect(jsonPath("$.path").value(URL + "/x"));
    }

    @Test
    void buscarPorDescricaoDeveRetornarJornada() throws Exception {
        when(jornadaService.buscarPorDescricao(JornadaFixture.DESCRICAO)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/descricao").param("descricao", JornadaFixture.DESCRICAO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void buscarPorDescricaoSemParametroDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL + "/descricao"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: descricao"));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void atualizarDeveRetornar200ComCamposParciais() throws Exception {
        when(jornadaService.atualizar(eq(ID), any())).thenReturn(retorno);

        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toleranciaMinutos\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));

        ArgumentCaptor<Jornada> captor = ArgumentCaptor.forClass(Jornada.class);
        verify(jornadaService).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(new Jornada(null, 5, null));
    }

    @Test
    void apagarDeveRetornar204() throws Exception {
        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isNoContent());

        verify(jornadaService).apagar(ID);
    }

    @Test
    void erroInesperadoDeveRetornar500() throws Exception {
        doThrow(new IllegalStateException("falha inesperada")).when(jornadaService).apagar(ID);

        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.erro").value("Internal Server Error"))
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
    }

    @Test
    void atualizarComFormatoInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toleranciaMinutos\": -1, \"dias\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasSize(2)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "toleranciaMinutos: Tolerância não pode ser negativa",
                        "dias: Informe os 7 dias da semana"
                )));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void descricaoDuplicadaNoIndiceDeveRetornar422() throws Exception {
        when(jornadaService.cadastrar(any())).thenThrow(new DuplicateKeyException("E11000 duplicate key"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Já existe uma jornada cadastrada com a descrição informada"));
    }

    @Test
    void metodoNaoSuportadoDeveRetornar405ComAllow() throws Exception {
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405));

        verifyNoInteractions(jornadaService);
    }

    @Test
    void tipoDeConteudoNaoSuportadoDeveRetornar415() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));

        verifyNoInteractions(jornadaService);
    }
}
