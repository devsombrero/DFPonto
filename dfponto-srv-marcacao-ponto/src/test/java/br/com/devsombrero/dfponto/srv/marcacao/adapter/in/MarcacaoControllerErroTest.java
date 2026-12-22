package br.com.devsombrero.dfponto.srv.marcacao.adapter.in;

import br.com.devsombrero.dfponto.srv.marcacao.adapter.in.rest.marcacao.MarcacaoController;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao.MarcacaoDocument;
import br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao.RegistrarMarcacaoUseCase;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.service.MarcacaoService;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.ArgumentMatchers.any;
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

@WebMvcTest(MarcacaoController.class)
class MarcacaoControllerErroTest {

    private static final String URL = "/api/v1/marcacoes";
    private static final String ID = MarcacaoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarcacaoService marcacaoService;

    @Test
    void corposInvalidosDevemListarCampos() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.detalhes", containsInAnyOrder(
                        "vinculoId: Vínculo é obrigatório",
                        "dataHora: Data e hora são obrigatórias",
                        "origem: Origem é obrigatória")));
        mockMvc.perform(patch(URL + "/{id}/desconsideracao", ID).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0]").value("justificativa: Justificativa é obrigatória"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vinculoId\": \"v\", \"dataHora\": \"2026-01-10T08:00:00\", "
                                + "\"origem\": \"AJUSTE\", \"justificativa\": \"" + "x".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0]").value("justificativa: Justificativa deve ter no máximo 500 caracteres"));
        verifyNoInteractions(marcacaoService);
    }

    @Test
    void parametrosAusentesOuInvalidosDevemRetornar400() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: vinculoId"));
        mockMvc.perform(get(URL).param("vinculoId", "v").param("dataInicio", "ontem"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(MarcacaoFixture.json("v", "2026-01-10T08:00:00", "RELOGIO")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        verifyNoInteractions(marcacaoService);
    }

    @Test
    void excecoesDeDominioDevemVirarStatusHttp() throws Exception {
        when(marcacaoService.buscarPorVinculo("v", null, null, 0, 0)).thenThrow(new RequisicaoInvalidaException("Parâmetros de paginação inválidos"));
        when(marcacaoService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Marcação não encontrada: x"));
        when(marcacaoService.registrar(any())).thenThrow(new EntidadeUnprocessableException("A marcação não pode estar no futuro"));

        mockMvc.perform(get(URL).param("vinculoId", "v").param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(MarcacaoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("A marcação não pode estar no futuro"));
    }

    @Test
    void chaveDuplicadaDeveRetornar422ConformeIndice() throws Exception {
        when(marcacaoService.registrar(any()))
                .thenThrow(new DuplicateKeyException("E11000 index: " + MarcacaoDocument.INDICE_MINUTO_VALIDO))
                .thenThrow(new DuplicateKeyException("E11000 index: " + MarcacaoDocument.INDICE_NSR));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(MarcacaoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value(RegistrarMarcacaoUseCase.MENSAGEM_MINUTO_DUPLICADO));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(MarcacaoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Outra marcação do vínculo foi registrada ao mesmo tempo, tente novamente"));
    }

    @Test
    void errosDoSpringEInesperadosDevemManterStatus() throws Exception {
        when(marcacaoService.buscarPorId(ID)).thenThrow(new IllegalStateException("falha"));
        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
