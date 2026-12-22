package br.com.devsombrero.dfponto.srv.apuracao.adapter.in;

import br.com.devsombrero.dfponto.srv.apuracao.adapter.in.rest.apuracao.ApuracaoController;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.apuracao.domain.service.ApuracaoService;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApuracaoController.class)
class ApuracaoControllerTest {

    private static final String URL = "/api/v1/apuracoes";
    private static final String REPROCESSAMENTO = "{\"vinculoId\":\"vinculo-1\",\"dataInicio\":\"2026-01-12\",\"dataFim\":\"2026-01-12\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApuracaoService apuracaoService;

    @Test
    void buscasDevemRetornar200() throws Exception {
        Paginado<?> pagina = new Paginado<>(List.of(ApuracaoFixture.retornoApuracao()), 0, 10, 1, 1L);
        when(apuracaoService.buscarPorId(ApuracaoFixture.ID)).thenReturn(ApuracaoFixture.retornoApuracao());
        when(apuracaoService.buscarPorData(VINCULO_ID, DATA)).thenReturn(ApuracaoFixture.retornoApuracao());
        when(apuracaoService.buscarPorVinculo(VINCULO_ID, null, null, 10, 0)).thenAnswer(inv -> pagina);
        when(apuracaoService.buscarPorVinculo(VINCULO_ID, DATA, LocalDate.of(2026, 1, 31), 5, 1)).thenAnswer(inv -> pagina);

        mockMvc.perform(get(URL + "/{id}", ApuracaoFixture.ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("NORMAL"))
                .andExpect(jsonPath("$.marcacoes[0]").value("08:00:00"));
        mockMvc.perform(get(URL).param("vinculoId", VINCULO_ID).param("data", "2026-01-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minutosPrevistos").value(480));
        mockMvc.perform(get(URL).param("vinculoId", VINCULO_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(1)));
        mockMvc.perform(get(URL).param("vinculoId", VINCULO_ID).param("dataInicio", "2026-01-12")
                        .param("dataFim", "2026-01-31").param("tamanhoPagina", "5").param("paginaAtual", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1));
    }

    @Test
    void reprocessarDeveRetornarApuracoes() throws Exception {
        when(apuracaoService.reprocessar(VINCULO_ID, DATA, DATA)).thenReturn(List.of(ApuracaoFixture.retornoApuracao()));

        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.APPLICATION_JSON).content(REPROCESSAMENTO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(ApuracaoFixture.ID));
    }

    @Test
    void requisicoesInvalidasDevemRetornar400() throws Exception {
        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", containsInAnyOrder(
                        "vinculoId: Vínculo é obrigatório",
                        "dataInicio: Data de início é obrigatória",
                        "dataFim: Data de fim é obrigatória")));
        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.APPLICATION_JSON).content("{\"dataInicio\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        mockMvc.perform(get(URL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: vinculoId"));
        mockMvc.perform(get(URL).param("vinculoId", VINCULO_ID).param("data", "hoje"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(apuracaoService);
    }

    @Test
    void excecoesDevemVirarStatusHttp() throws Exception {
        when(apuracaoService.buscarPorVinculo(VINCULO_ID, null, null, 0, 0))
                .thenThrow(new RequisicaoInvalidaException("Parâmetros de paginação inválidos"));
        when(apuracaoService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Apuração não encontrada: x"));
        when(apuracaoService.buscarPorId("erro")).thenThrow(new IllegalStateException("falha"));
        when(apuracaoService.reprocessar(VINCULO_ID, DATA, DATA))
                .thenThrow(new EntidadeUnprocessableException("Vínculo não encontrado: vinculo-1"))
                .thenThrow(new DuplicateKeyException("E11000"));

        mockMvc.perform(get(URL).param("vinculoId", VINCULO_ID).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetros de paginação inválidos"));
        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/x"));
        mockMvc.perform(get(URL + "/{id}", "erro"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.APPLICATION_JSON).content(REPROCESSAMENTO))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Vínculo não encontrado: vinculo-1"));
        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.APPLICATION_JSON).content(REPROCESSAMENTO))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("A apuração foi recalculada ao mesmo tempo, tente novamente"));
        mockMvc.perform(delete(URL + "/{id}", ApuracaoFixture.ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
