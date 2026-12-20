package br.com.devsombrero.dfponto.srv.vinculo.adapter.in;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.rest.vinculo.VinculoController;
import br.com.devsombrero.dfponto.srv.vinculo.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.service.VinculoService;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VinculoController.class)
class VinculoControllerTest {

    private static final String URL = "/api/v1/vinculos";
    private static final String ID = VinculoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VinculoService vinculoService;

    private final RetornoVinculo retorno = VinculoFixture.retornoVinculo();

    @Test
    void buscarPaginadoDeveUsarValoresPadrao() throws Exception {
        when(vinculoService.buscarPaginado(10, 0)).thenReturn(new Paginado<>(List.of(retorno), 0, 10, 1, 1L));
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.conteudo[0].matricula").value(VinculoFixture.MATRICULA));
    }

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(vinculoService.cadastrar(any())).thenReturn(retorno);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VinculoFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.dataAdmissao").value("2026-01-05"));
        ArgumentCaptor<Vinculo> captor = ArgumentCaptor.forClass(Vinculo.class);
        verify(vinculoService).cadastrar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(VinculoFixture.vinculoNovo());
    }

    @Test
    void buscasPorIdETrabalhadorDevemRetornar200() throws Exception {
        when(vinculoService.buscarPorId(ID)).thenReturn(retorno);
        when(vinculoService.buscarPorTrabalhadorId("t1")).thenReturn(List.of(retorno));
        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empresaId").value(VinculoFixture.EMPRESA_ID));
        mockMvc.perform(get(URL + "/trabalhador").param("trabalhadorId", "t1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void atualizarDeveRepassarSomenteCamposInformados() throws Exception {
        when(vinculoService.atualizar(eq(ID), any())).thenReturn(retorno);
        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salario\": 4000, \"status\": \"AFASTADO\"}"))
                .andExpect(status().isOk());
        ArgumentCaptor<Vinculo> captor = ArgumentCaptor.forClass(Vinculo.class);
        verify(vinculoService).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue().salario()).isEqualByComparingTo("4000");
        assertThat(captor.getValue().status()).isEqualTo(StatusVinculo.AFASTADO);
        assertThat(captor.getValue().matricula()).isNull();
    }

    @Test
    void desligarDeveRetornar200() throws Exception {
        when(vinculoService.desligar(ID, LocalDate.of(2026, 6, 30), "Pedido de demissão")).thenReturn(retorno);
        mockMvc.perform(patch(URL + "/{id}/desligamento", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataDemissao\": \"2026-06-30\", \"motivoDesligamento\": \"Pedido de demissão\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void apagarDeveRetornar204() throws Exception {
        mockMvc.perform(delete(URL + "/{id}", ID)).andExpect(status().isNoContent());
        verify(vinculoService).apagar(ID);
    }
}
