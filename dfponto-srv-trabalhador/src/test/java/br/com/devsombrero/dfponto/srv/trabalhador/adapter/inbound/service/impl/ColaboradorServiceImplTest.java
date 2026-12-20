package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.service.impl;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.*;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColaboradorServiceImplTest {

    @Mock
    private StartCadastroColaboradorUseCase start;
    @Mock
    private RegistrarDadosPessoaisColaboradorUseCase dadosPessoais;
    @Mock
    private RegistrarContatosColaboradorUseCase contatos;
    @Mock
    private RegistrarEnderecoColaboradorUseCase endereco;
    @Mock
    private RegistrarDocumentosColaboradorUseCase documentos;
    @Mock
    private FinalizarCadastroColaboradorUseCase finalizar;
    @Mock
    private BuscarColaboradoresViaFiltrosUseCase filtros;
    @Mock
    private BuscarColaboradorPorIdUseCase buscarPorId;
    @Mock
    private AtualizarColaboradorUseCase atualizar;
    @Mock
    private ApagarColaboradorUseCase apagar;

    @InjectMocks
    private ColaboradorServiceImpl service;

    private final RetornoEtapaCadastro etapa = new RetornoEtapaCadastro("1", EtapaCadastro.CONTATOS);
    private final RetornoColaborador retorno = TrabalhadorFixture.retornoColaborador();

    @Test
    void etapasDoCadastroDevemDelegarParaCasosDeUso() {
        RequisicaoDadosPessoais reqDados = mock(RequisicaoDadosPessoais.class);
        RequisicaoContatos reqContatos = new RequisicaoContatos("1", null);
        RequisicaoEndereco reqEndereco = new RequisicaoEndereco("1", null);
        RequisicaoDocumentos reqDocumentos = new RequisicaoDocumentos("1", null);
        RequisicaoFinalizacaoCadastro reqFinalizar = new RequisicaoFinalizacaoCadastro("1", null);
        when(start.executar()).thenReturn(etapa);
        when(dadosPessoais.preencherDadosPessoais(reqDados)).thenReturn(etapa);
        when(contatos.preencherContatos(reqContatos)).thenReturn(etapa);
        when(endereco.preencherEndereco(reqEndereco)).thenReturn(etapa);
        when(documentos.preencherDocumentos(reqDocumentos)).thenReturn(etapa);
        when(finalizar.finalizarCadastro(reqFinalizar)).thenReturn(etapa);

        assertThat(service.iniciarCadastro()).isSameAs(etapa);
        assertThat(service.registrarDadosPessoais(reqDados)).isSameAs(etapa);
        assertThat(service.registrarContato(reqContatos)).isSameAs(etapa);
        assertThat(service.registrarEndereco(reqEndereco)).isSameAs(etapa);
        assertThat(service.registrarDocumentos(reqDocumentos)).isSameAs(etapa);
        assertThat(service.finalizarCadastro(reqFinalizar)).isSameAs(etapa);
    }

    @Test
    void consultasEAlteracoesDevemDelegarParaCasosDeUso() {
        RequisicaoFiltroColaborador filtro = new RequisicaoFiltroColaborador(null, null, null, null, null, 0, 10);
        RequisicaoAtualizacaoColaborador atualizacao = mock(RequisicaoAtualizacaoColaborador.class);
        when(filtros.buscar(filtro)).thenReturn(new Paginado<>(List.<Colaborador>of(TrabalhadorFixture.colaborador()), 0, 1, 1, 10));
        when(buscarPorId.buscarPorId("1")).thenReturn(retorno);
        when(atualizar.atualizar("1", atualizacao)).thenReturn(retorno);

        assertThat(service.buscarPorFiltros(filtro).getConteudo()).extracting(RetornoColaborador::id).containsExactly(TrabalhadorFixture.ID);
        assertThat(service.buscarPorId("1")).isSameAs(retorno);
        assertThat(service.atualizar("1", atualizacao)).isSameAs(retorno);
        service.apagar("1");
        verify(apagar).apagar("1");
    }
}
