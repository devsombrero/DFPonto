package br.com.devsombrero.dfponto.srv.cargo.adapter.in;

import br.com.devsombrero.dfponto.srv.cargo.adapter.in.rest.cargo.CargoController;
import br.com.devsombrero.dfponto.srv.cargo.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.cargo.domain.service.CargoService;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.springframework.dao.DuplicateKeyException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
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

@WebMvcTest(CargoController.class)
class CargoControllerTest {

    private static final String URL = "/api/v1/cargos";
    private static final String ID = CargoFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CargoService cargoService;

    private final RetornoCargo retorno = CargoFixture.retornoCargo();

    @Test
    void buscarPaginadoDeveUsarValoresPadrao() throws Exception {
        when(cargoService.buscarPaginado(10, 0, null))
                .thenReturn(new Paginado<>(List.of(retorno), 0, 10, 1, 1L));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.conteudo[0].cbo").value(CargoFixture.CBO));
    }

    @Test
    void buscarPaginadoComParametroInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("tamanhoPagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': abc"));

        verifyNoInteractions(cargoService);
    }

    @Test
    void buscarPaginadoComRegraInvalidaDeveRetornar400() throws Exception {
        when(cargoService.buscarPaginado(0, 0, null))
                .thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetros inválidos"));
    }

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(cargoService.cadastrar(any())).thenReturn(retorno);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CargoFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.status").value("ATIVO"));

        ArgumentCaptor<Cargo> captor = ArgumentCaptor.forClass(Cargo.class);
        verify(cargoService).cadastrar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(CargoFixture.cargoNovo());
    }

    @Test
    void cadastrarComCamposInvalidosDeveRetornar400ComDetalhes() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\", \"cbo\": \"12\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.path").value(URL))
                .andExpect(jsonPath("$.detalhes", hasSize(2)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "nome: Nome é obrigatório",
                        "cbo: CBO deve ter 6 dígitos"
                )));

        verifyNoInteractions(cargoService);
    }

    @Test
    void cadastrarComJsonMalformadoDeveRetornar400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));

        verifyNoInteractions(cargoService);
    }

    @Test
    void cadastrarDuplicadoDeveRetornar422() throws Exception {
        when(cargoService.cadastrar(any()))
                .thenThrow(new EntidadeUnprocessableException("Já existe um cargo cadastrado com o nome: X"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CargoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem").value("Já existe um cargo cadastrado com o nome: X"));
    }

    @Test
    void buscarPorIdDeveRetornarCargo() throws Exception {
        when(cargoService.buscarPorId(ID)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(CargoFixture.NOME))
                .andExpect(jsonPath("$.nivel").value("Pleno"));
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404() throws Exception {
        when(cargoService.buscarPorId("x"))
                .thenThrow(new EntidadeNotFoundException("Cargo não encontrado: x"));

        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value("Cargo não encontrado: x"))
                .andExpect(jsonPath("$.path").value(URL + "/x"));
    }

    @Test
    void buscarPaginadoDeveFiltrarPorStatus() throws Exception {
        when(cargoService.buscarPaginado(5, 1, StatusCargo.INATIVO))
                .thenReturn(new Paginado<>(List.of(), 1, 5, 0, 0L));

        mockMvc.perform(get(URL)
                        .param("tamanhoPagina", "5")
                        .param("paginaAtual", "1")
                        .param("status", "INATIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(0)));
    }

    @Test
    void buscarPaginadoComStatusInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("status", "SUSPENSO"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cargoService);
    }

    @Test
    void atualizarDeveRetornar200ComCamposParciais() throws Exception {
        when(cargoService.atualizar(eq(ID), any())).thenReturn(retorno);

        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nivel\": \"Sênior\", \"status\": \"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));

        ArgumentCaptor<Cargo> captor = ArgumentCaptor.forClass(Cargo.class);
        verify(cargoService).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue().nivel()).isEqualTo("Sênior");
        assertThat(captor.getValue().status()).isEqualTo(StatusCargo.INATIVO);
        assertThat(captor.getValue().nome()).isNull();
        assertThat(captor.getValue().cbo()).isNull();
    }

    @Test
    void apagarDeveRetornar204() throws Exception {
        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isNoContent());

        verify(cargoService).apagar(ID);
    }

    @Test
    void erroInesperadoDeveRetornar500() throws Exception {
        doThrow(new IllegalStateException("falha inesperada")).when(cargoService).apagar(ID);

        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.erro").value("Internal Server Error"))
                .andExpect(jsonPath("$.mensagem").value("Erro interno no servidor"));
    }

    @Test
    void atualizarComFormatoInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cbo\": \"2124-05\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasSize(1)))
                .andExpect(jsonPath("$.detalhes[0]").value("cbo: CBO deve ter 6 dígitos"));

        verifyNoInteractions(cargoService);
    }

    @Test
    void nomeDuplicadoNoIndiceDeveRetornar422() throws Exception {
        when(cargoService.cadastrar(any())).thenThrow(new DuplicateKeyException("E11000 duplicate key"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CargoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Já existe um cargo cadastrado com o nome informado"));
    }

    @Test
    void metodoNaoSuportadoDeveRetornar405ComAllow() throws Exception {
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405));

        verifyNoInteractions(cargoService);
    }

    @Test
    void tipoDeConteudoNaoSuportadoDeveRetornar415() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));

        verifyNoInteractions(cargoService);
    }
}
