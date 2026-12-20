package br.com.devsombrero.dfponto.srv.departamento.adapter.in;

import br.com.devsombrero.dfponto.srv.departamento.adapter.in.rest.departamento.DepartamentoController;
import br.com.devsombrero.dfponto.srv.departamento.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.departamento.domain.service.DepartamentoService;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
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

@WebMvcTest(DepartamentoController.class)
class DepartamentoControllerTest {

    private static final String URL = "/api/v1/departamentos";
    private static final String ID = DepartamentoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartamentoService departamentoService;

    private final RetornoDepartamento retorno = DepartamentoFixture.retornoDepartamento();

    @Test
    void buscarPaginadoDeveUsarValoresPadrao() throws Exception {
        when(departamentoService.buscarPaginado(10, 0, null))
                .thenReturn(new Paginado<>(List.of(retorno), 0, 10, 1, 1L));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.conteudo[0].codigo").value(DepartamentoFixture.CODIGO));
    }

    @Test
    void buscarPaginadoComParametroInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("tamanhoPagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': abc"));

        verifyNoInteractions(departamentoService);
    }

    @Test
    void buscarPaginadoComRegraInvalidaDeveRetornar400() throws Exception {
        when(departamentoService.buscarPaginado(0, 0, null))
                .thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetros inválidos"));
    }

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(departamentoService.cadastrar(any())).thenReturn(retorno);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<Departamento> captor = ArgumentCaptor.forClass(Departamento.class);
        verify(departamentoService).cadastrar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(DepartamentoFixture.departamentoNovo());
    }

    @Test
    void cadastrarComCamposInvalidosDeveRetornar400ComDetalhes() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\", \"codigo\": \"ti-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.path").value(URL))
                .andExpect(jsonPath("$.detalhes", hasSize(2)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "nome: Nome é obrigatório",
                        "codigo: Código deve ter até 10 letras maiúsculas ou dígitos"
                )));

        verifyNoInteractions(departamentoService);
    }

    @Test
    void cadastrarComJsonMalformadoDeveRetornar400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));

        verifyNoInteractions(departamentoService);
    }

    @Test
    void cadastrarDuplicadoDeveRetornar422() throws Exception {
        when(departamentoService.cadastrar(any()))
                .thenThrow(new EntidadeUnprocessableException("Já existe um departamento cadastrado com o código: X"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem").value("Já existe um departamento cadastrado com o código: X"));
    }

    @Test
    void buscarPorIdDeveRetornarDepartamento() throws Exception {
        when(departamentoService.buscarPorId(ID)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(DepartamentoFixture.NOME))
                .andExpect(jsonPath("$.centroCusto").value("CC-100"));
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404() throws Exception {
        when(departamentoService.buscarPorId("x"))
                .thenThrow(new EntidadeNotFoundException("Departamento não encontrado: x"));

        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value("Departamento não encontrado: x"))
                .andExpect(jsonPath("$.path").value(URL + "/x"));
    }

    @Test
    void buscarPaginadoDeveFiltrarPorStatus() throws Exception {
        when(departamentoService.buscarPaginado(5, 1, StatusDepartamento.INATIVO))
                .thenReturn(new Paginado<>(List.of(), 1, 5, 0, 0L));

        mockMvc.perform(get(URL)
                        .param("tamanhoPagina", "5")
                        .param("paginaAtual", "1")
                        .param("status", "INATIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(0)));
    }

    @Test
    void buscarPaginadoComStatusInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("status", "SUSPENSO"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(departamentoService);
    }

    @Test
    void buscarPorCodigoDeveRetornarDepartamento() throws Exception {
        when(departamentoService.buscarPorCodigo(DepartamentoFixture.CODIGO)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/codigo").param("codigo", DepartamentoFixture.CODIGO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void buscarPorCodigoSemParametroDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL + "/codigo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: codigo"));

        verifyNoInteractions(departamentoService);
    }

    @Test
    void atualizarDeveRetornar200ComCamposParciais() throws Exception {
        when(departamentoService.atualizar(eq(ID), any())).thenReturn(retorno);

        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"centroCusto\": \"CC-200\", \"status\": \"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));

        ArgumentCaptor<Departamento> captor = ArgumentCaptor.forClass(Departamento.class);
        verify(departamentoService).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue().centroCusto()).isEqualTo("CC-200");
        assertThat(captor.getValue().status()).isEqualTo(StatusDepartamento.INATIVO);
        assertThat(captor.getValue().nome()).isNull();
        assertThat(captor.getValue().codigo()).isNull();
    }

    @Test
    void apagarDeveRetornar204() throws Exception {
        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isNoContent());

        verify(departamentoService).apagar(ID);
    }

    @Test
    void erroInesperadoDeveRetornar500() throws Exception {
        doThrow(new IllegalStateException("falha inesperada")).when(departamentoService).apagar(ID);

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
                        .content("{\"codigo\": \"2124-05\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasSize(1)))
                .andExpect(jsonPath("$.detalhes[0]").value("codigo: Código deve ter até 10 letras maiúsculas ou dígitos"));

        verifyNoInteractions(departamentoService);
    }

    @Test
    void codigoDuplicadoNoIndiceDeveRetornar422() throws Exception {
        when(departamentoService.cadastrar(any())).thenThrow(new DuplicateKeyException("E11000 duplicate key"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Já existe um departamento cadastrado com o código informado"));
    }

    @Test
    void metodoNaoSuportadoDeveRetornar405ComAllow() throws Exception {
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405));

        verifyNoInteractions(departamentoService);
    }

    @Test
    void tipoDeConteudoNaoSuportadoDeveRetornar415() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));

        verifyNoInteractions(departamentoService);
    }
}
