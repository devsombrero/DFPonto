package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.impl;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Rg;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColaboradorServiceImplTest {

    @Mock
    private StartCadastroColaboradorUseCase startCadastroColaboradorUseCase;

    @Mock
    private RegistrarDadosPessoaisColaboradorUseCase registrarDadosPessoaisColaboradorUseCase;

    @Mock
    private RegistrarContatosColaboradorUseCase registrarContatosColaboradorUseCase;

    @Mock
    private RegistrarEnderecoColaboradorUseCase registrarEnderecoColaboradorUseCase;

    @Mock
    private RegistrarDocumentosColaboradorUseCase registrarDocumentosColaboradorUseCase;

    @Mock
    private FinalizarCadastroColaboradorUseCase finalizarCadastroColaboradorUseCase;

    @Mock
    private BuscarColaboradoresViaFiltrosUseCase buscarColaboradoresViaFiltrosUseCase;

    @InjectMocks
    private ColaboradorServiceImpl colaboradorService;

    @Test
    void deveIniciarCadastro() {

        RetornoEtapaCadastro retorno =
                new RetornoEtapaCadastro(
                        "CAD001",
                        EtapaCadastro.DADOS_PESSOAIS
                );

        when(startCadastroColaboradorUseCase.executar())
                .thenReturn(retorno);

        RetornoEtapaCadastro resultado =
                colaboradorService.iniciarCadastro();

        assertEquals(retorno, resultado);

        verify(startCadastroColaboradorUseCase)
                .executar();
    }

    @Test
    void deveRegistrarDadosPessoais() {

        RequisicaoDadosPessoais requisicao =
                mock(RequisicaoDadosPessoais.class);

        RetornoEtapaCadastro retorno =
                new RetornoEtapaCadastro(
                        "CAD001",
                        EtapaCadastro.CONTATOS
                );

        when(
                registrarDadosPessoaisColaboradorUseCase
                        .preencherDadosPessoais(requisicao)
        ).thenReturn(retorno);

        RetornoEtapaCadastro resultado =
                colaboradorService.registrarDadosPessoais(
                        requisicao
                );

        assertEquals(retorno, resultado);

        verify(registrarDadosPessoaisColaboradorUseCase)
                .preencherDadosPessoais(requisicao);
    }

    @Test
    void deveRegistrarContato() {

        RequisicaoContatos requisicao =
                mock(RequisicaoContatos.class);

        RetornoEtapaCadastro retorno =
                new RetornoEtapaCadastro(
                        "CAD001",
                        EtapaCadastro.ENDERECOS
                );

        when(
                registrarContatosColaboradorUseCase
                        .preencherContatos(requisicao)
        ).thenReturn(retorno);

        RetornoEtapaCadastro resultado =
                colaboradorService.registrarContato(
                        requisicao
                );

        assertEquals(retorno, resultado);

        verify(registrarContatosColaboradorUseCase)
                .preencherContatos(requisicao);
    }

    @Test
    void deveRegistrarEndereco() {

        RequisicaoEndereco requisicao =
                mock(RequisicaoEndereco.class);

        RetornoEtapaCadastro retorno =
                new RetornoEtapaCadastro(
                        "CAD001",
                        EtapaCadastro.DOCUMENTOS
                );

        when(
                registrarEnderecoColaboradorUseCase
                        .preencherEndereco(requisicao)
        ).thenReturn(retorno);

        RetornoEtapaCadastro resultado =
                colaboradorService.registrarEndereco(
                        requisicao
                );

        assertEquals(retorno, resultado);

        verify(registrarEnderecoColaboradorUseCase)
                .preencherEndereco(requisicao);
    }

    @Test
    void deveRegistrarDocumentos() {

        RequisicaoDocumentos requisicao =
                mock(RequisicaoDocumentos.class);

        RetornoEtapaCadastro retorno =
                new RetornoEtapaCadastro(
                        "CAD001",
                        EtapaCadastro.FOTO
                );

        when(
                registrarDocumentosColaboradorUseCase
                        .preencherDocumentos(requisicao)
        ).thenReturn(retorno);

        RetornoEtapaCadastro resultado =
                colaboradorService.registrarDocumentos(
                        requisicao
                );

        assertEquals(retorno, resultado);

        verify(registrarDocumentosColaboradorUseCase)
                .preencherDocumentos(requisicao);
    }

    @Test
    void deveFinalizarCadastro() {

        RequisicaoFinalizacaoCadastro requisicao =
                mock(RequisicaoFinalizacaoCadastro.class);

        RetornoEtapaCadastro retorno =
                new RetornoEtapaCadastro(
                        "CAD001",
                        EtapaCadastro.FINALIZADO
                );

        when(
                finalizarCadastroColaboradorUseCase
                        .finalizarCadastro(requisicao)
        ).thenReturn(retorno);

        RetornoEtapaCadastro resultado =
                colaboradorService.finalizarCadastro(
                        requisicao
                );

        assertEquals(retorno, resultado);

        verify(finalizarCadastroColaboradorUseCase)
                .finalizarCadastro(requisicao);
    }

    @Test
    void deveBuscarColaboradoresPorFiltros() {

        RequisicaoFiltroColaborador requisicao =
                new RequisicaoFiltroColaborador(
                        "TENANT-01",
                        "COLAB-01",
                        "João Silva",
                        new Cpf("12345678901"),
                        new Rg("1234567", "SSP", "PE"),
                        0,
                        10
                );

        Colaborador colaborador = mock(Colaborador.class);

        Paginado<Colaborador> retorno =
                new Paginado<>(
                        java.util.List.of(colaborador),
                        0,
                        1,
                        1,
                        10
                );

        when(
                buscarColaboradoresViaFiltrosUseCase
                        .buscar(requisicao)
        ).thenReturn(retorno);

        Paginado<RetornoColaborador> resultado =
                colaboradorService.buscarPorFiltros(
                        requisicao
                );

        assertEquals(1, resultado.getConteudo().size());
        assertEquals(0, resultado.getPaginaAtual());
        assertEquals(1, resultado.getTotalPaginas());
        assertEquals(1, resultado.getTotalConteudo());

        verify(buscarColaboradoresViaFiltrosUseCase)
                .buscar(requisicao);
    }
}