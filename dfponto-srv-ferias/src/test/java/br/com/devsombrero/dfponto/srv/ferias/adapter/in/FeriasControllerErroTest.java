package br.com.devsombrero.dfponto.srv.ferias.adapter.in;

import br.com.devsombrero.dfponto.srv.ferias.adapter.in.rest.ferias.FeriasController;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.service.FeriasService;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FeriasController.class)
class FeriasControllerErroTest {

    private static final String URL = "/api/v1/ferias";
    private static final String ID = FeriasFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FeriasService feriasService;

    @Test
    void cadastroVazioDeveListarCamposObrigatorios() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.detalhes", containsInAnyOrder(
                        "vinculoId: Vínculo é obrigatório",
                        "periodoAquisitivoInicio: Início do período aquisitivo é obrigatório",
                        "dataInicio: Data de início é obrigatória",
                        "dias: Dias é obrigatório")));
        verifyNoInteractions(feriasService);
    }

    @Test
    void parametrosAusentesOuInvalidosDevemRetornar400() throws Exception {
        mockMvc.perform(get(URL + "/vinculo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: vinculoId"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(FeriasFixture.json("v", "2025-01-02", "2026-01-05", 31, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0]").value("dias: Férias devem ter no máximo 30 dias"));
        mockMvc.perform(patch(URL + "/{id}/cancelamento", ID).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0]").value("motivo: Motivo é obrigatório"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"dias\": \"muitos\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL).param("tamanhoPagina", "dez"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': dez"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"dataInicio\": \"05/01/2026\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        verifyNoInteractions(feriasService);
    }

    @Test
    void excecoesDeDominioDevemVirarStatusHttp() throws Exception {
        when(feriasService.buscarPaginado(0, 0)).thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));
        when(feriasService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Ferias não encontrado: x"));
        when(feriasService.cadastrar(any())).thenThrow(new EntidadeUnprocessableException("Vínculo não encontrado ou inativo: v"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(FeriasFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Vínculo não encontrado ou inativo: v"));
    }

    @Test
    void errosDoSpringEInesperadosDevemManterStatus() throws Exception {
        when(feriasService.buscarPorId(ID)).thenThrow(new IllegalStateException("falha"));
        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
        mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
