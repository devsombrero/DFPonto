package br.com.devsombrero.dfponto.srv.ferias.adapter.in;

import br.com.devsombrero.dfponto.srv.ferias.adapter.in.rest.ferias.FeriasController;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.ferias.domain.service.FeriasService;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FeriasController.class)
class FeriasControllerTest {

    private static final String URL = "/api/v1/ferias";
    private static final String ID = FeriasFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FeriasService feriasService;

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(feriasService.cadastrar(FeriasFixture.feriasNovas())).thenReturn(FeriasFixture.retornoFerias());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(FeriasFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.dataInicio").value("2026-01-05"))
                .andExpect(jsonPath("$.dataFim").value("2026-01-24"))
                .andExpect(jsonPath("$.diasAbono").value(10))
                .andExpect(jsonPath("$.status").value("PROGRAMADA"));
    }

    @Test
    void buscasDevemRetornar200() throws Exception {
        when(feriasService.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(FeriasFixture.retornoFerias()), 0, 10, 1, 1L));
        when(feriasService.buscarPorId(ID)).thenReturn(FeriasFixture.retornoFerias());
        when(feriasService.buscarPorVinculoId("v")).thenReturn(List.of(FeriasFixture.retornoFerias()));

        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.conteudo", hasSize(1)));
        mockMvc.perform(get(URL + "/{id}", ID)).andExpect(status().isOk()).andExpect(jsonPath("$.vinculoId").value("vinculo-1"));
        mockMvc.perform(get(URL + "/vinculo").param("vinculoId", "v")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void atualizarECancelarDevemDelegar() throws Exception {
        when(feriasService.atualizar(eq(ID), any())).thenReturn(FeriasFixture.retornoFerias());

        mockMvc.perform(patch(URL + "/{id}", ID).contentType(MediaType.APPLICATION_JSON).content("{\"dias\": 15}"))
                .andExpect(status().isOk());
        verify(feriasService).atualizar(ID, FeriasFixture.alteracao(null, 15, null));
        when(feriasService.cancelar(ID, "Lançado errado")).thenReturn(FeriasFixture.retornoFerias());
        mockMvc.perform(patch(URL + "/{id}/cancelamento", ID).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Lançado errado\"}"))
                .andExpect(status().isOk());
        verify(feriasService).cancelar(ID, "Lançado errado");
    }
}
