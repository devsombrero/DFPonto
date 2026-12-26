package br.com.devsombrero.dfponto.srv.bancohoras.adapter.in;

import br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.rest.bancohoras.BancoHorasController;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.ItemExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.service.BancoHorasService;
import br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BancoHorasController.class)
class BancoHorasControllerTest {

    private static final String URL = "/api/v1/banco-horas";
    private static final String LANCAMENTO = "{\"vinculoId\":\"vinculo-1\",\"data\":\"2026-01-12\","
            + "\"tipo\":\"AJUSTE\",\"minutos\":60,\"justificativa\":\"Ajuste de horas\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BancoHorasService bancoHorasService;

    @Test
    void registrarDeveRetornar201() throws Exception {
        when(bancoHorasService.registrar(VINCULO_ID, DATA, TipoLancamento.AJUSTE, 60, "Ajuste de horas"))
                .thenReturn(BancoHorasFixture.retornoManual());

        mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.APPLICATION_JSON).content(LANCAMENTO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.origem").value("MANUAL"));
    }

    @Test
    void consultasDevemRetornar200() throws Exception {
        LocalDate fim = LocalDate.of(2026, 1, 31);
        when(bancoHorasService.buscarPorId(ID)).thenReturn(BancoHorasFixture.retornoManual());
        when(bancoHorasService.saldo(VINCULO_ID)).thenReturn(new RetornoSaldo(VINCULO_ID, 90));
        when(bancoHorasService.extrato(VINCULO_ID, DATA, fim)).thenReturn(new RetornoExtrato(VINCULO_ID, DATA, fim, 30,
                List.of(new ItemExtrato(BancoHorasFixture.retornoManual(), 90)), 90));

        mockMvc.perform(get(URL + "/lancamentos/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("AJUSTE"));
        mockMvc.perform(get(URL + "/saldo").param("vinculoId", VINCULO_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoMinutos").value(90));
        mockMvc.perform(get(URL + "/extrato").param("vinculoId", VINCULO_ID)
                        .param("dataInicio", "2026-01-12").param("dataFim", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoAnterior").value(30))
                .andExpect(jsonPath("$.lancamentos", hasSize(1)))
                .andExpect(jsonPath("$.lancamentos[0].saldoAcumulado").value(90))
                .andExpect(jsonPath("$.saldoFinal").value(90));
    }

    @Test
    void removerDeveRetornar204() throws Exception {
        mockMvc.perform(delete(URL + "/lancamentos/{id}", ID))
                .andExpect(status().isNoContent());

        verify(bancoHorasService).remover(ID);
    }

    @Test
    void requisicoesInvalidasDevemRetornar400() throws Exception {
        mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", containsInAnyOrder(
                        "vinculoId: Vínculo é obrigatório",
                        "data: Data é obrigatória",
                        "tipo: Tipo é obrigatório",
                        "minutos: Minutos são obrigatórios",
                        "justificativa: Justificativa é obrigatória")));
        mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.APPLICATION_JSON).content("{\"tipo\":\"BONUS\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));
        mockMvc.perform(get(URL + "/saldo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: vinculoId"));
        mockMvc.perform(get(URL + "/extrato").param("vinculoId", VINCULO_ID)
                        .param("dataInicio", "hoje").param("dataFim", "2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'dataInicio': hoje"));
        verifyNoInteractions(bancoHorasService);
    }

    @Test
    void excecoesDevemVirarStatusHttp() throws Exception {
        LocalDate inicio = LocalDate.of(2026, 1, 31);
        when(bancoHorasService.extrato(VINCULO_ID, inicio, DATA))
                .thenThrow(new RequisicaoInvalidaException("Data de fim não pode ser anterior à data de início"));
        when(bancoHorasService.buscarPorId("x")).thenThrow(new EntidadeNotFoundException("Lançamento não encontrado: x"));
        when(bancoHorasService.buscarPorId("erro")).thenThrow(new IllegalStateException("falha"));
        doThrow(new EntidadeUnprocessableException("Lançamentos automáticos só mudam pelo reprocessamento da apuração"))
                .when(bancoHorasService).remover("auto");
        when(bancoHorasService.registrar(VINCULO_ID, DATA, TipoLancamento.AJUSTE, 60, "Ajuste de horas"))
                .thenThrow(new DuplicateKeyException("E11000"));

        mockMvc.perform(get(URL + "/extrato").param("vinculoId", VINCULO_ID)
                        .param("dataInicio", "2026-01-31").param("dataFim", "2026-01-12"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Data de fim não pode ser anterior à data de início"));
        mockMvc.perform(get(URL + "/lancamentos/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value(URL + "/lancamentos/x"));
        mockMvc.perform(get(URL + "/lancamentos/{id}", "erro"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
        mockMvc.perform(delete(URL + "/lancamentos/{id}", "auto"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Lançamentos automáticos só mudam pelo reprocessamento da apuração"));
        mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.APPLICATION_JSON).content(LANCAMENTO))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O lançamento foi alterado ao mesmo tempo, tente novamente"));
        mockMvc.perform(put(URL + "/lancamentos/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
        mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
