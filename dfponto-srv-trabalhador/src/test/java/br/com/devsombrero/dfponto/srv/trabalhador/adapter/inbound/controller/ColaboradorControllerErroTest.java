package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.controller;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.service.ColaboradorService;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ColaboradorController.class)
class ColaboradorControllerErroTest {

    private static final String URL = "/api/v1/colaboradores";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ColaboradorService service;

    @Test
    void camposObrigatoriosDevemRetornar400() throws Exception {
        mockMvc.perform(patch(URL + "/dados-pessoais").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "cadastroId: Cadastro é obrigatório", "nome: Nome é obrigatório", "cpf: CPF é obrigatório")));
        mockMvc.perform(patch(URL + "/finalizacao").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void corpoMalformadoDeveRetornar400() throws Exception {
        mockMvc.perform(patch(URL + "/contatos").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
    }

    @Test
    void excecoesDeDominioDevemSerTraduzidas() throws Exception {
        when(service.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Colaborador não encontrado: x"));
        when(service.atualizar(eq("1"), any())).thenThrow(new RequisicaoInvalidaException("CPF inválido: 1"));
        when(service.atualizar(eq("2"), any())).thenThrow(new EntidadeUnprocessableException("CPF duplicado"));

        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Colaborador não encontrado: x"))
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(patch(URL + "/{id}", "1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("CPF inválido: 1"));
        mockMvc.perform(patch(URL + "/{id}", "2").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("CPF duplicado"));
    }

    @Test
    void cpfDuplicadoNoIndiceDeveRetornar422() throws Exception {
        when(service.finalizarCadastro(any())).thenThrow(new DuplicateKeyException("E11000"));

        mockMvc.perform(patch(URL + "/finalizacao").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cadastroId\":\"c1\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Já existe um colaborador cadastrado com o CPF informado"));
    }

    @Test
    void erroInesperadoDeveRetornar500SemDetalhes() throws Exception {
        doThrow(new IllegalStateException("segredo")).when(service).apagar("1");

        mockMvc.perform(delete(URL + "/{id}", "1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
    }

    @Test
    void errosDoSpringDevemManterStatus() throws Exception {
        mockMvc.perform(put(URL + "/{id}", "1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
        mockMvc.perform(patch(URL + "/contatos").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
        mockMvc.perform(get(URL).param("pagina", "abc"))
                .andExpect(status().isBadRequest());
    }
}
