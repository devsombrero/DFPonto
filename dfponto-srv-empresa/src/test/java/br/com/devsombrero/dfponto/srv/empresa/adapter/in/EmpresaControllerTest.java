package br.com.devsombrero.dfponto.srv.empresa.adapter.in;

import br.com.devsombrero.dfponto.srv.empresa.adapter.in.rest.empresa.EmpresaController;
import br.com.devsombrero.dfponto.srv.empresa.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.empresa.domain.service.EmpresaService;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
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

@WebMvcTest(EmpresaController.class)
class EmpresaControllerTest {

    private static final String URL = "/api/v1/empresas";
    private static final String ID = EmpresaFixture.ID;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmpresaService empresaService;

    private final RetornoEmpresa retorno = EmpresaFixture.retornoEmpresa();

    @Test
    void buscarPaginadoDeveUsarValoresPadrao() throws Exception {
        when(empresaService.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(retorno), 0, 10, 1, 1L));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.conteudo[0].cnpj").value(EmpresaFixture.CNPJ));
    }

    @Test
    void buscarPaginadoComParametroInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL).param("tamanhoPagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'tamanhoPagina': abc"));

        verifyNoInteractions(empresaService);
    }

    @Test
    void buscarPaginadoComRegraInvalidaDeveRetornar400() throws Exception {
        when(empresaService.buscarPaginado(0, 0))
                .thenThrow(new RequisicaoInvalidaException("Parâmetros inválidos"));

        mockMvc.perform(get(URL).param("tamanhoPagina", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetros inválidos"));
    }

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        when(empresaService.cadastrar(any())).thenReturn(retorno);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.status").value("ATIVA"));

        ArgumentCaptor<Empresa> captor = ArgumentCaptor.forClass(Empresa.class);
        verify(empresaService).cadastrar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(EmpresaFixture.empresaNova());
    }

    @Test
    void cadastrarComCamposInvalidosDeveRetornar400ComDetalhes() throws Exception {
        String body = """
                {
                  "razaoSocial": "",
                  "cnpj": "123",
                  "email": "invalido",
                  "telefone": "",
                  "endereco": {
                    "logradouro": "",
                    "numero": "",
                    "bairro": "",
                    "cidade": "",
                    "uf": "sp",
                    "cep": "1"
                  }
                }
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Erro de validação dos campos da requisição"))
                .andExpect(jsonPath("$.path").value(URL))
                .andExpect(jsonPath("$.detalhes", hasSize(10)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "razaoSocial: Razão social é obrigatória",
                        "cnpj: CNPJ deve ter 14 dígitos",
                        "email: E-mail inválido",
                        "telefone: Telefone é obrigatório",
                        "endereco.uf: UF deve ter duas letras maiúsculas",
                        "endereco.cep: CEP deve ter 8 dígitos"
                )));

        verifyNoInteractions(empresaService);
    }

    @Test
    void cadastrarComJsonMalformadoDeveRetornar400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razaoSocial\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado"));

        verifyNoInteractions(empresaService);
    }

    @Test
    void cadastrarDuplicadoDeveRetornar422() throws Exception {
        when(empresaService.cadastrar(any()))
                .thenThrow(new EntidadeUnprocessableException("Já existe uma empresa cadastrada com o CNPJ: 1"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem").value("Já existe uma empresa cadastrada com o CNPJ: 1"));
    }

    @Test
    void buscarPorIdDeveRetornarEmpresa() throws Exception {
        when(empresaService.buscarPorId(ID)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razaoSocial").value("DF Ponto Ltda"))
                .andExpect(jsonPath("$.endereco.uf").value("SP"));
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404() throws Exception {
        when(empresaService.buscarPorId("x"))
                .thenThrow(new EntidadeNotFoundException("Empresa não encontrada: x"));

        mockMvc.perform(get(URL + "/{id}", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value("Empresa não encontrada: x"))
                .andExpect(jsonPath("$.path").value(URL + "/x"));
    }

    @Test
    void buscarPorCnpjDeveRetornarEmpresa() throws Exception {
        when(empresaService.buscarPorCnpj(EmpresaFixture.CNPJ)).thenReturn(retorno);

        mockMvc.perform(get(URL + "/cnpj").param("cnpj", EmpresaFixture.CNPJ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void buscarPorCnpjSemParametroDeveRetornar400() throws Exception {
        mockMvc.perform(get(URL + "/cnpj"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: cnpj"));

        verifyNoInteractions(empresaService);
    }

    @Test
    void atualizarDeveRetornar200ComCamposParciais() throws Exception {
        when(empresaService.atualizar(eq(ID), any())).thenReturn(retorno);

        mockMvc.perform(patch(URL + "/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razaoSocial\": \"Nova Razão\", \"status\": \"INATIVA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));

        ArgumentCaptor<Empresa> captor = ArgumentCaptor.forClass(Empresa.class);
        verify(empresaService).atualizar(eq(ID), captor.capture());
        assertThat(captor.getValue().razaoSocial()).isEqualTo("Nova Razão");
        assertThat(captor.getValue().cnpj()).isNull();
        assertThat(captor.getValue().endereco()).isNull();
    }

    @Test
    void apagarDeveRetornar204() throws Exception {
        mockMvc.perform(delete(URL + "/{id}", ID))
                .andExpect(status().isNoContent());

        verify(empresaService).apagar(ID);
    }

    @Test
    void erroInesperadoDeveRetornar500() throws Exception {
        doThrow(new IllegalStateException("falha inesperada")).when(empresaService).apagar(ID);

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
                        .content("{\"cnpj\": \"12.345.678/0001-99\", \"email\": \"invalido\", \"endereco\": {\"cep\": \"1\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes", hasSize(3)))
                .andExpect(jsonPath("$.detalhes", hasItems(
                        "cnpj: CNPJ deve ter 14 dígitos",
                        "email: E-mail inválido",
                        "endereco.cep: CEP deve ter 8 dígitos"
                )));

        verifyNoInteractions(empresaService);
    }

    @Test
    void cnpjDuplicadoNoIndiceDeveRetornar422() throws Exception {
        when(empresaService.cadastrar(any())).thenThrow(new DuplicateKeyException("E11000 duplicate key"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Já existe uma empresa cadastrada com o CNPJ informado"));
    }

    @Test
    void metodoNaoSuportadoDeveRetornar405ComAllow() throws Exception {
        mockMvc.perform(put(URL + "/{id}", ID))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405));

        verifyNoInteractions(empresaService);
    }

    @Test
    void tipoDeConteudoNaoSuportadoDeveRetornar415() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));

        verifyNoInteractions(empresaService);
    }
}
