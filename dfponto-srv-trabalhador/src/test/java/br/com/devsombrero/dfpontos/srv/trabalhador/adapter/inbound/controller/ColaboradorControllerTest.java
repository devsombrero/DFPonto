package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.controller;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.ContatosRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.DadosPessoaisRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.DocumentosRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.EnderecoRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.FinalizacaoCadastroRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.ColaboradorService;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ColaboradorController.class)
class ColaboradorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ColaboradorService colaboradorService;

    @Test
    @DisplayName("Deve iniciar cadastro")
    void deveIniciarCadastro() throws Exception {

        when(colaboradorService.iniciarCadastro())
                .thenReturn(
                        new RetornoEtapaCadastro(
                                "CAD001",
                                EtapaCadastro.DADOS_PESSOAIS
                        )
                );

        mockMvc.perform(
                        post("/api/v1/colaboradores")
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cadastroId").value("CAD001"))
                .andExpect(jsonPath("$.etapaCadastro").value("DADOS_PESSOAIS"));

        verify(colaboradorService).iniciarCadastro();
    }

    @Test
    @DisplayName("Deve registrar dados pessoais")
    void deveRegistrarDadosPessoais() throws Exception {

        DadosPessoaisRequest request =
                new DadosPessoaisRequest(
                        "CAD001",
                        "João Silva",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        EstadoCivil.SOLTEIRO,
                        "Brasileiro",
                        null
                );

        when(colaboradorService.registrarDadosPessoais(any()))
                .thenReturn(
                        new RetornoEtapaCadastro(
                                "CAD001",
                                EtapaCadastro.CONTATOS
                        )
                );

        mockMvc.perform(
                        patch("/api/v1/colaboradores/dados-pessoais")
                                .contentType(APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value("CAD001"))
                .andExpect(jsonPath("$.etapaCadastro").value("CONTATOS"));

        verify(colaboradorService).registrarDadosPessoais(any());
    }

    @Test
    @DisplayName("Deve registrar contatos")
    void deveRegistrarContato() throws Exception {

        ContatosRequest request =
                new ContatosRequest(
                        "CAD001",
                        null
                );

        when(colaboradorService.registrarContato(any()))
                .thenReturn(
                        new RetornoEtapaCadastro(
                                "CAD001",
                                EtapaCadastro.ENDERECOS
                        )
                );

        mockMvc.perform(
                        patch("/api/v1/colaboradores/contatos")
                                .contentType(APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value("CAD001"))
                .andExpect(jsonPath("$.etapaCadastro").value("ENDERECOS"));

        verify(colaboradorService).registrarContato(any());
    }

    @Test
    @DisplayName("Deve registrar endereço")
    void deveRegistrarEndereco() throws Exception {

        EnderecoRequest request =
                new EnderecoRequest(
                        "CAD001",
                        null
                );

        when(colaboradorService.registrarEndereco(any()))
                .thenReturn(
                        new RetornoEtapaCadastro(
                                "CAD001",
                                EtapaCadastro.DOCUMENTOS
                        )
                );

        mockMvc.perform(
                        patch("/api/v1/colaboradores/enderecos")
                                .contentType(APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value("CAD001"))
                .andExpect(jsonPath("$.etapaCadastro").value("DOCUMENTOS"));

        verify(colaboradorService).registrarEndereco(any());
    }

    @Test
    @DisplayName("Deve registrar documentos")
    void deveRegistrarDocumentos() throws Exception {

        DocumentosRequest request =
                new DocumentosRequest(
                        "CAD001",
                        null
                );

        when(colaboradorService.registrarDocumentos(any()))
                .thenReturn(
                        new RetornoEtapaCadastro(
                                "CAD001",
                                EtapaCadastro.FOTO
                        )
                );

        mockMvc.perform(
                        patch("/api/v1/colaboradores/documentos")
                                .contentType(APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value("CAD001"))
                .andExpect(jsonPath("$.etapaCadastro").value("FOTO"));

        verify(colaboradorService).registrarDocumentos(any());
    }

    @Test
    @DisplayName("Deve finalizar cadastro")
    void deveFinalizarCadastro() throws Exception {

        FinalizacaoCadastroRequest request =
                new FinalizacaoCadastroRequest(
                        "CAD001",
                        "https://imagem.com/foto.jpg"
                );

        when(colaboradorService.finalizarCadastro(any()))
                .thenReturn(
                        new RetornoEtapaCadastro(
                                "CAD001",
                                EtapaCadastro.FINALIZADO
                        )
                );

        mockMvc.perform(
                        patch("/api/v1/colaboradores/finalizacao")
                                .contentType(APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadastroId").value("CAD001"))
                .andExpect(jsonPath("$.etapaCadastro").value("FINALIZADO"));

        verify(colaboradorService).finalizarCadastro(any());
    }

    @Test
    @DisplayName("Deve buscar colaboradores por filtros")
    void deveBuscarColaboradoresPorFiltros() throws Exception {

        RetornoColaborador colaborador =
                new RetornoColaborador(
                        "COLAB-01",
                        "TENANT-01",
                        "MAT001",
                        "João Silva",
                        "João Silva",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        Paginado<RetornoColaborador> retorno =
                new Paginado<>(
                        java.util.List.of(colaborador),
                        0,
                        1,
                        1,
                        10
                );

        when(
                colaboradorService.buscarPorFiltros(any())
        ).thenReturn(retorno);

        mockMvc.perform(
                        get("/api/v1/colaboradores")
                                .param("tenantId", "TENANT-01")
                                .param("nome", "João Silva")
                                .param("cpf", "12345678901")
                                .param("pagina", "0")
                                .param("tamanho", "10")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paginaAtual").value(0))
                .andExpect(jsonPath("$.totalPaginas").value(1))
                .andExpect(jsonPath("$.totalConteudo").value(1))
                .andExpect(jsonPath("$.tamanhoElementos").value(10))
                .andExpect(jsonPath("$.conteudo[0].id").value("COLAB-01"))
                .andExpect(jsonPath("$.conteudo[0].tenantId").value("TENANT-01"))
                .andExpect(jsonPath("$.conteudo[0].matricula").value("MAT001"))
                .andExpect(jsonPath("$.conteudo[0].nome").value("João Silva"));

        verify(colaboradorService)
                .buscarPorFiltros(any());
    }
}