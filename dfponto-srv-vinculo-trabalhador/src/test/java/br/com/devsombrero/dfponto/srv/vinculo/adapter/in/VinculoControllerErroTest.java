package br.com.devsombrero.dfponto.srv.vinculo.adapter.in;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.rest.vinculo.VinculoController;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.service.VinculoService;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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

@WebMvcTest(VinculoController.class)
class VinculoControllerErroTest {

    private static final String URL = "/api/v1/vinculos";
    private static final String ID = VinculoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VinculoService vinculoService;

    @Test
    void cadastroVazioDeveListarCamposObrigatorios() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.detalhes", hasSize(9)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "trabalhadorId: Trabalhador é obrigatório",
                        "tipoContrato: Tipo de contrato é obrigatório",
                        "cargaHorariaSemanal: Carga horária semanal é obrigatória")));
        verifyNoInteractions(vinculoService);
    }

    @Test
    void valoresForaDosLimitesDevemRetornar400() throws Exception {
        mockMvc.perform(patch(URL + "/{id}", ID).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salario\": 0, \"cargaHorariaSemanal\": 2641}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "salario: Salário deve ser maior que zero",
                        "cargaHorariaSemanal: Carga horária semanal não pode passar de 44 horas (2640 minutos)")));
        mockMvc.perform(patch(URL + "/{id}/desligamento", ID).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasSize(2)));
        verifyNoInteractions(vinculoService);
    }

    @Test
    void parametrosEJsonInvalidosDevemRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("tamanhoPagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': abc"));
        mockMvc.perform(get(URL + "/trabalhador"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: trabalhadorId"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"matricula\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        verifyNoInteractions(vinculoService);
    }

    @Test
    void excecoesDeDominioDevemVirarStatusHttp() throws Exception {
        when(vinculoService.buscarPaginado(0, 0)).thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));
        when(vinculoService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Vínculo não encontrado: x"));
        when(vinculoService.cadastrar(any())).thenThrow(new EntidadeUnprocessableException("Cargo não encontrado ou inativo: c"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VinculoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Cargo não encontrado ou inativo: c"));
    }

    @Test
    void matriculaDuplicadaNoIndiceDeveRetornar422() throws Exception {
        when(vinculoService.cadastrar(any())).thenThrow(new DuplicateKeyException("E11000 duplicate key"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VinculoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Já existe um vínculo com a matrícula informada nesta empresa"));
    }

    @Test
    void vinculoAtivoDuplicadoNoIndiceDeveRetornar422() throws Exception {
        when(vinculoService.cadastrar(any())).thenThrow(
                new DuplicateKeyException("E11000 duplicate key index: uk_vinculo_trabalhador_empresa_ativo"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VinculoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O trabalhador já possui um vínculo ATIVO nesta empresa"));
    }

    @Test
    void errosDoSpringEInesperadosDevemManterStatus() throws Exception {
        doThrow(new IllegalStateException("falha")).when(vinculoService).apagar(ID);
        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
        mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
