package br.com.devsombrero.dfponto.srv.marcacao.adapter.in;

import br.com.devsombrero.dfponto.srv.marcacao.adapter.in.rest.marcacao.MarcacaoController;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.marcacao.domain.service.MarcacaoService;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarcacaoController.class)
class MarcacaoControllerTest {

    private static final String URL = "/api/v1/marcacoes";
    private static final String ID = MarcacaoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarcacaoService marcacaoService;

    @Test
    void registrarDeveRetornar201() throws Exception {
        when(marcacaoService.registrar(MarcacaoFixture.marcacaoNova())).thenReturn(MarcacaoFixture.retornoMarcacao());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(MarcacaoFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.nsr").value(1))
                .andExpect(jsonPath("$.status").value("VALIDA"));
    }

    @Test
    void buscasDevemRetornar200() throws Exception {
        Paginado<?> pagina = new Paginado<>(List.of(MarcacaoFixture.retornoMarcacao()), 0, 10, 1, 1L);
        LocalDate dia = LocalDate.of(2026, 1, 10);
        when(marcacaoService.buscarPorId(ID)).thenReturn(MarcacaoFixture.retornoMarcacao());
        when(marcacaoService.buscarPorVinculo("v", null, null, 10, 0)).thenAnswer(inv -> pagina);
        when(marcacaoService.buscarPorVinculo("v", dia, dia, 5, 1)).thenAnswer(inv -> pagina);

        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vinculoId").value(MarcacaoFixture.VINCULO_ID));
        mockMvc.perform(get(URL).param("vinculoId", "v"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(1)));
        mockMvc.perform(get(URL).param("vinculoId", "v").param("dataInicio", "2026-01-10")
                        .param("dataFim", "2026-01-10").param("tamanhoPagina", "5").param("paginaAtual", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1));
    }

    @Test
    void desconsiderarDeveDelegar() throws Exception {
        when(marcacaoService.desconsiderar(ID, "Duplicada")).thenReturn(MarcacaoFixture.retornoMarcacao());

        mockMvc.perform(patch(URL + "/{id}/desconsideracao", ID).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"justificativa\": \"Duplicada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }
}
