package br.com.devsombrero.dfponto.srv.afastamento.adapter.in;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.rest.afastamento.AfastamentoController;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.afastamento.domain.service.AfastamentoService;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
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

@WebMvcTest(AfastamentoController.class)
class AfastamentoControllerTest {

    private static final String URL = "/api/v1/afastamentos";
    private static final String ID = AfastamentoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AfastamentoService afastamentoService;

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(afastamentoService.cadastrar(AfastamentoFixture.afastamentoNovo())).thenReturn(AfastamentoFixture.retornoAfastamento());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(AfastamentoFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.dataInicio").value("2026-01-05"))
                .andExpect(jsonPath("$.tipo").value("ATESTADO_MEDICO"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void buscasDevemRetornar200() throws Exception {
        when(afastamentoService.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(AfastamentoFixture.retornoAfastamento()), 0, 10, 1, 1L));
        when(afastamentoService.buscarPorId(ID)).thenReturn(AfastamentoFixture.retornoAfastamento());
        when(afastamentoService.buscarPorVinculoId("v")).thenReturn(List.of(AfastamentoFixture.retornoAfastamento()));

        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.conteudo", hasSize(1)));
        mockMvc.perform(get(URL + "/{id}", ID)).andExpect(status().isOk()).andExpect(jsonPath("$.vinculoId").value("vinculo-1"));
        mockMvc.perform(get(URL + "/vinculo").param("vinculoId", "v")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void atualizarECancelarDevemDelegar() throws Exception {
        when(afastamentoService.atualizar(eq(ID), any())).thenReturn(AfastamentoFixture.retornoAfastamento());

        mockMvc.perform(patch(URL + "/{id}", ID).contentType(MediaType.APPLICATION_JSON).content("{\"dataFim\": \"2026-06-30\"}"))
                .andExpect(status().isOk());
        verify(afastamentoService).atualizar(ID, AfastamentoFixture.alteracao(null, null, LocalDate.parse("2026-06-30")));
        when(afastamentoService.cancelar(ID, "Lançado errado")).thenReturn(AfastamentoFixture.retornoAfastamento());
        mockMvc.perform(patch(URL + "/{id}/cancelamento", ID).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Lançado errado\"}"))
                .andExpect(status().isOk());
        verify(afastamentoService).cancelar(ID, "Lançado errado");
    }
}
