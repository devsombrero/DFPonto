package br.com.devsombrero.dfponto.srv.escala.adapter.in;

import br.com.devsombrero.dfponto.srv.escala.adapter.in.rest.escala.EscalaController;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.escala.domain.service.EscalaService;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EscalaController.class)
class EscalaControllerErroTest {

    private static final String URL = "/api/v1/escalas";
    private static final String ID = EscalaFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EscalaService escalaService;

    @Test
    void cadastroVazioDeveListarCamposObrigatorios() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.detalhes", containsInAnyOrder(
                        "vinculoId: Vínculo é obrigatório",
                        "jornadaId: Jornada é obrigatória",
                        "dataInicio: Data de início é obrigatória")));
        verifyNoInteractions(escalaService);
    }

    @Test
    void parametrosAusentesOuInvalidosDevemRetornar400() throws Exception {
        mockMvc.perform(get(URL + "/vinculo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: vinculoId"));
        mockMvc.perform(get(URL + "/vigente").param("vinculoId", "v").param("data", "ontem"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"dataInicio\": \"05/01/2026\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        verifyNoInteractions(escalaService);
    }

    @Test
    void excecoesDeDominioDevemVirarStatusHttp() throws Exception {
        when(escalaService.buscarPaginado(0, 0)).thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));
        when(escalaService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Escala não encontrada: x"));
        when(escalaService.cadastrar(any())).thenThrow(new EntidadeUnprocessableException("Jornada não encontrada: j"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(EscalaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Jornada não encontrada: j"));
    }

    @Test
    void inicioDuplicadoNoIndiceDeveRetornar422() throws Exception {
        when(escalaService.cadastrar(any())).thenThrow(new DuplicateKeyException("E11000 duplicate key"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(EscalaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O período informado se sobrepõe a outra escala do vínculo"));
    }

    @Test
    void errosDoSpringEInesperadosDevemManterStatus() throws Exception {
        doThrow(new IllegalStateException("falha")).when(escalaService).apagar(ID);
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
