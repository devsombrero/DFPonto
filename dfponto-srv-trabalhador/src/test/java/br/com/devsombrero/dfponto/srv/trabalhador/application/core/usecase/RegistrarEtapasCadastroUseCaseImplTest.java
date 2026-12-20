package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Contatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class RegistrarEtapasCadastroUseCaseImplTest {

    private static final String ID = TrabalhadorFixture.CADASTRO_ID;

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    private CadastroColaborador cadastro;

    @BeforeEach
    void setUp() {
        cadastro = CadastroColaborador.criar();
        cadastro.setId(ID);
    }

    @Test
    void contatosDevemAvancarParaEnderecos() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(cadastroGateway.salvar(cadastro)).thenReturn(cadastro);
        Contatos contatos = new Contatos("a@b.com", null, "11", null);

        RetornoEtapaCadastro retorno = new RegistrarContatosColaboradorUseCaseImpl(cadastroGateway)
                .preencherContatos(new RequisicaoContatos(ID, contatos));

        assertThat(retorno).isEqualTo(new RetornoEtapaCadastro(ID, EtapaCadastro.ENDERECOS));
        assertThat(cadastro.getColaborador().getContatos()).isSameAs(contatos);
    }

    @Test
    void enderecoDeveAvancarParaDocumentos() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(cadastroGateway.salvar(cadastro)).thenReturn(cadastro);

        RetornoEtapaCadastro retorno = new RegistrarEnderecoColaboradorUseCaseImpl(cadastroGateway)
                .preencherEndereco(new RequisicaoEndereco(ID, TrabalhadorFixture.endereco()));

        assertThat(retorno.etapaCadastro()).isEqualTo(EtapaCadastro.DOCUMENTOS);
        assertThat(cadastro.getColaborador().getEndereco().getCidade()).isEqualTo("São Paulo");
    }

    @Test
    void documentosDevemAvancarParaFoto() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(cadastroGateway.salvar(cadastro)).thenReturn(cadastro);

        RetornoEtapaCadastro retorno = new RegistrarDocumentosColaboradorUseCaseImpl(cadastroGateway)
                .preencherDocumentos(new RequisicaoDocumentos(ID, TrabalhadorFixture.documentos()));

        assertThat(retorno.etapaCadastro()).isEqualTo(EtapaCadastro.FOTO);
        assertThat(cadastro.getColaborador().getDocumentos().getCtpsNumero()).isEqualTo("1234567");
    }

    @Test
    void cadastroInexistenteDeveLancar404EmTodasAsEtapas() {
        when(cadastroGateway.buscarPorId("x")).thenReturn(Optional.empty());
        String mensagem = "Não foi encontrado um cadastro com esse cadastroId: x";

        assertThatThrownBy(() -> new RegistrarContatosColaboradorUseCaseImpl(cadastroGateway)
                .preencherContatos(new RequisicaoContatos("x", null)))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> new RegistrarEnderecoColaboradorUseCaseImpl(cadastroGateway)
                .preencherEndereco(new RequisicaoEndereco("x", null)))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> new RegistrarDocumentosColaboradorUseCaseImpl(cadastroGateway)
                .preencherDocumentos(new RequisicaoDocumentos("x", null)))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage(mensagem);
        verify(cadastroGateway, never()).salvar(any());
    }

    @Test
    void requisicaoNulaDeveLancar400EmTodasAsEtapas() {
        assertThatThrownBy(() -> new RegistrarContatosColaboradorUseCaseImpl(cadastroGateway).preencherContatos(null))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Contatos não podem ser nulos");
        assertThatThrownBy(() -> new RegistrarEnderecoColaboradorUseCaseImpl(cadastroGateway).preencherEndereco(null))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Endereço não pode ser nulo");
        assertThatThrownBy(() -> new RegistrarDocumentosColaboradorUseCaseImpl(cadastroGateway).preencherDocumentos(null))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Documentos não podem ser nulos");
    }
}
