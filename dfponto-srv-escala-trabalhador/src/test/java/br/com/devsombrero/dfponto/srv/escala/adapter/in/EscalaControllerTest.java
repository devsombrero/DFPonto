package br.com.devsombrero.dfponto.srv.escala.adapter.in;

import br.com.devsombrero.dfponto.srv.escala.adapter.in.rest.escala.EscalaController;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.escala.domain.service.EscalaService;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EscalaController.class)
class EscalaControllerTest {

    private static final String URL = "/api/v1/escalas";
    private static final String ID = EscalaFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EscalaService escalaService;

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(escalaService.cadastrar(EscalaFixture.escalaNova())).thenReturn(EscalaFixture.retornoEscala());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(EscalaFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.dataInicio").value("2026-01-05"));
    }

    @Test
    void buscasDevemRetornar200() throws Exception {
        when(escalaService.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(EscalaFixture.retornoEscala()), 0, 10, 1, 1L));
        when(escalaService.buscarPorId(ID)).thenReturn(EscalaFixture.retornoEscala());
        when(escalaService.buscarPorVinculoId("v")).thenReturn(List.of(EscalaFixture.retornoEscala()));
        when(escalaService.buscarVigente("v", LocalDate.parse("2026-02-01"))).thenReturn(EscalaFixture.retornoEscala());
        when(escalaService.buscarVigente("v", null)).thenReturn(EscalaFixture.retornoEscala());

        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.conteudo", hasSize(1)));
        mockMvc.perform(get(URL + "/{id}", ID)).andExpect(status().isOk()).andExpect(jsonPath("$.vinculoId").value("vinculo-1"));
        mockMvc.perform(get(URL + "/vinculo").param("vinculoId", "v")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get(URL + "/vigente").param("vinculoId", "v").param("data", "2026-02-01"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.jornadaId").value("jornada-1"));
        mockMvc.perform(get(URL + "/vigente").param("vinculoId", "v")).andExpect(status().isOk());
    }

    @Test
    void atualizarEApagarDevemDelegar() throws Exception {
        when(escalaService.atualizar(eq(ID), any())).thenReturn(EscalaFixture.retornoEscala());

        mockMvc.perform(patch(URL + "/{id}", ID).contentType(MediaType.APPLICATION_JSON).content("{\"dataFim\": \"2026-06-30\"}"))
                .andExpect(status().isOk());
        verify(escalaService).atualizar(ID, EscalaFixture.alteracao(null, null, LocalDate.parse("2026-06-30")));
        mockMvc.perform(delete(URL + "/{id}", ID)).andExpect(status().isNoContent());
        verify(escalaService).apagar(ID);
    }
}
