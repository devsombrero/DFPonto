package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.impl;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.FinalizarCadastroColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarContatosColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDadosPessoaisColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDocumentosColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarEnderecoColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.StartCadastroColaboradorUseCase;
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
}