package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.controller;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.service.ColaboradorService;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ColaboradorController.class)
class ColaboradorControllerTest {

    private static final String URL = "/api/v1/colaboradores";
    private static final String ID = TrabalhadorFixture.ID;

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ColaboradorService service;

    private RetornoEtapaCadastro etapa(EtapaCadastro etapa) {
        return new RetornoEtapaCadastro("c1", etapa);
    }

    @Test
    void iniciarCadastroDeveRetornar201() throws Exception {
        when(service.iniciarCadastro()).thenReturn(etapa(EtapaCadastro.DADOS_PESSOAIS));

        mockMvc.perform(post(URL))
                .andExpect(status().isCreated())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.cadastroId").value("c1"))
                .andExpect(jsonPath("$.etapaCadastro").value("DADOS_PESSOAIS"));
    }

    @Test
    void etapasDoCadastroDevemRetornar200() throws Exception {
        when(service.registrarDadosPessoais(any())).thenReturn(etapa(EtapaCadastro.CONTATOS));
        when(service.registrarContato(any())).thenReturn(etapa(EtapaCadastro.ENDERECOS));
        when(service.registrarEndereco(any())).thenReturn(etapa(EtapaCadastro.DOCUMENTOS));
        when(service.registrarDocumentos(any())).thenReturn(etapa(EtapaCadastro.FOTO));
        when(service.finalizarCadastro(any())).thenReturn(new RetornoEtapaCadastro(ID, EtapaCadastro.FINALIZADO));

        mockMvc.perform(patch(URL + "/dados-pessoais").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cadastroId\":\"c1\",\"nome\":\"Maria\",\"cpf\":{\"cpf\":\"" + TrabalhadorFixture.CPF + "\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapaCadastro").value("CONTATOS"));
        mockMvc.perform(patch(URL + "/contatos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cadastroId\":\"c1\",\"contatos\":{\"celular\":\"11\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapaCadastro").value("ENDERECOS"));
        mockMvc.perform(patch(URL + "/enderecos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cadastroId\":\"c1\",\"endereco\":{\"cidade\":\"Brasília\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapaCadastro").value("DOCUMENTOS"));
        mockMvc.perform(patch(URL + "/documentos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cadastroId\":\"c1\",\"documentos\":{\"cnhNumero\":\"1\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapaCadastro").value("FOTO"));
        mockMvc.perform(patch(URL + "/finalizacao").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cadastroId\":\"c1\",\"urlFoto\":\"foto.jpg\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cadastroId").value(ID));

        ArgumentCaptor<RequisicaoDadosPessoais> dados = ArgumentCaptor.forClass(RequisicaoDadosPessoais.class);
        verify(service).registrarDadosPessoais(dados.capture());
        assertThat(dados.getValue().cpf().getCpf()).isEqualTo(TrabalhadorFixture.CPF);
        ArgumentCaptor<RequisicaoContatos> contatos = ArgumentCaptor.forClass(RequisicaoContatos.class);
        verify(service).registrarContato(contatos.capture());
        assertThat(contatos.getValue().contatos().getCelular()).isEqualTo("11");
        ArgumentCaptor<RequisicaoEndereco> endereco = ArgumentCaptor.forClass(RequisicaoEndereco.class);
        verify(service).registrarEndereco(endereco.capture());
        assertThat(endereco.getValue().endereco().getCidade()).isEqualTo("Brasília");
        ArgumentCaptor<RequisicaoDocumentos> documentos = ArgumentCaptor.forClass(RequisicaoDocumentos.class);
        verify(service).registrarDocumentos(documentos.capture());
        assertThat(documentos.getValue().documentos().getCnhNumero()).isEqualTo("1");
        ArgumentCaptor<RequisicaoFinalizacaoCadastro> finalizacao = ArgumentCaptor.forClass(RequisicaoFinalizacaoCadastro.class);
        verify(service).finalizarCadastro(finalizacao.capture());
        assertThat(finalizacao.getValue().urlFoto()).isEqualTo("foto.jpg");
    }

    @Test
    void buscarPorFiltrosDeveNormalizarParametros() throws Exception {
        when(service.buscarPorFiltros(any()))
                .thenReturn(new Paginado<>(List.of(TrabalhadorFixture.retornoColaborador()), 0, 1, 1, 10));

        mockMvc.perform(get(URL).param("cpf", "529.982.247-25").param("rg", "123").param("pagina", "1").param("tamanho", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].cpf.cpf").value(TrabalhadorFixture.CPF));
        mockMvc.perform(get(URL).param("cpf", " ").param("rg", " "))
                .andExpect(status().isOk());
        mockMvc.perform(get(URL)).andExpect(status().isOk());
        mockMvc.perform(get(URL).param("cpf", " abc ")).andExpect(status().isOk());

        ArgumentCaptor<RequisicaoFiltroColaborador> filtro = ArgumentCaptor.forClass(RequisicaoFiltroColaborador.class);
        verify(service, org.mockito.Mockito.times(4)).buscarPorFiltros(filtro.capture());
        assertThat(filtro.getAllValues().get(0).cpf().getCpf()).isEqualTo(TrabalhadorFixture.CPF);
        assertThat(filtro.getAllValues().get(0).rg().getNumero()).isEqualTo("123");
        assertThat(filtro.getAllValues().get(0).pagina()).isEqualTo(1);
        assertThat(filtro.getAllValues().get(0).tamanho()).isEqualTo(5);
        assertThat(filtro.getAllValues().get(1).cpf()).isNull();
        assertThat(filtro.getAllValues().get(1).rg()).isNull();
        assertThat(filtro.getAllValues().get(2).pagina()).isZero();
        assertThat(filtro.getAllValues().get(2).tamanho()).isEqualTo(10);
        assertThat(filtro.getAllValues().get(3).cpf().getCpf()).isEqualTo("abc");
    }

    @Test
    void crudPorIdDeveFuncionar() throws Exception {
        when(service.buscarPorId(ID)).thenReturn(TrabalhadorFixture.retornoColaborador());
        when(service.atualizar(eq(ID), any())).thenReturn(TrabalhadorFixture.retornoColaborador());

        mockMvc.perform(get(URL + "/{id}", ID))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ATIVO"));
        mockMvc.perform(patch(URL + "/{id}", ID).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria Souza\",\"status\":\"INATIVO\",\"endereco\":{\"cidade\":\"Brasília\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(ID));
        mockMvc.perform(delete(URL + "/{id}", ID)).andExpect(status().isNoContent());

        ArgumentCaptor<RequisicaoAtualizacaoColaborador> atualizacao = ArgumentCaptor.forClass(RequisicaoAtualizacaoColaborador.class);
        verify(service).atualizar(eq(ID), atualizacao.capture());
        assertThat(atualizacao.getValue().nome()).isEqualTo("Maria Souza");
        assertThat(atualizacao.getValue().status()).isEqualTo(Status.INATIVO);
        assertThat(atualizacao.getValue().endereco().getCidade()).isEqualTo("Brasília");
        assertThat(atualizacao.getValue().cpf()).isNull();
        verify(service).apagar(ID);
    }
}
