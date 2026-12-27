package br.com.devsombrero.dfponto.srv.afastamento.adapter.in;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.rest.afastamento.AfastamentoController;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.service.AfastamentoService;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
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

@WebMvcTest(AfastamentoController.class)
class AfastamentoControllerErroTest {

    private static final String URL = "/api/v1/afastamentos";
    private static final String ID = AfastamentoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AfastamentoService afastamentoService;

    @Test
    void cadastroVazioDeveListarCamposObrigatorios() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.detalhes", containsInAnyOrder(
                        "vinculoId: Vínculo é obrigatório",
                        "tipo: Tipo é obrigatório",
                        "dataInicio: Data de início é obrigatória")));
        verifyNoInteractions(afastamentoService);
    }

    @Test
    void parametrosAusentesOuInvalidosDevemRetornar400() throws Exception {
        mockMvc.perform(get(URL + "/vinculo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: vinculoId"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(AfastamentoFixture.json("v", "ATESTADO_MEDICO", "2026-01-05", "2026-01-06", "J1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0]").value("cid: CID inválido"));
        mockMvc.perform(patch(URL + "/{id}/cancelamento", ID).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0]").value("motivo: Motivo é obrigatório"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"tipo\": \"FERIAS\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL).param("tamanhoPagina", "dez"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': dez"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"dataInicio\": \"05/01/2026\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        verifyNoInteractions(afastamentoService);
    }

    @Test
    void excecoesDeDominioDevemVirarStatusHttp() throws Exception {
        when(afastamentoService.buscarPaginado(0, 0)).thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));
        when(afastamentoService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Afastamento não encontrado: x"));
        when(afastamentoService.cadastrar(any())).thenThrow(new EntidadeUnprocessableException("Vínculo não encontrado ou inativo: v"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(AfastamentoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Vínculo não encontrado ou inativo: v"));
    }

    @Test
    void errosDoSpringEInesperadosDevemManterStatus() throws Exception {
        when(afastamentoService.buscarPorId(ID)).thenThrow(new IllegalStateException("falha"));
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
