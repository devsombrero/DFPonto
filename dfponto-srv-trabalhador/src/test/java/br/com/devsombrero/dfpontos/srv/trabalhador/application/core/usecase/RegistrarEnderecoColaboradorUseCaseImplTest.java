package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Endereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrarEnderecoColaboradorUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    @InjectMocks
    private RegistrarEnderecoColaboradorUseCaseImpl useCase;

    private RequisicaoEndereco requisicao;
    private CadastroColaborador cadastro;
    private String cadastroId;

    @BeforeEach
    void setup() {
        cadastroId = "CAD-123456";

        requisicao = mock(RequisicaoEndereco.class);
        cadastro = mock(CadastroColaborador.class);
    }

    @Test
    void devePreencherEnderecoComSucesso() {

        Endereco endereco = mock(Endereco.class);
        Colaborador colaborador = mock(Colaborador.class);

        when(requisicao.cadastroId()).thenReturn(cadastroId);
        when(requisicao.endereco()).thenReturn(endereco);

        when(cadastro.getColaborador()).thenReturn(colaborador);

        when(cadastroGateway.buscarPorId(cadastroId))
                .thenReturn(Optional.of(cadastro));

        when(cadastroGateway.salvar(cadastro))
                .thenReturn(cadastro);

        when(cadastro.getId())
                .thenReturn(cadastroId);

        when(cadastro.getEtapaAtual())
                .thenReturn(EtapaCadastro.DOCUMENTOS);

        RetornoEtapaCadastro retorno =
                useCase.preencherEndereco(requisicao);

        assertNotNull(retorno);
        assertEquals(cadastroId, retorno.cadastroId());
        assertEquals(
                EtapaCadastro.DOCUMENTOS,
                retorno.etapaCadastro()
        );

        verify(cadastroGateway).buscarPorId(cadastroId);
        verify(colaborador).setEndereco(endereco);
        verify(cadastro).avancarPara(EtapaCadastro.DOCUMENTOS);
        verify(cadastroGateway).salvar(cadastro);
    }

    @Test
    void deveLancarExcecaoQuandoRequisicaoForNula() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.preencherEndereco(null)
                );

        assertEquals(
                "Endereço não pode ser nulo",
                exception.getMessage()
        );

        verifyNoInteractions(cadastroGateway);
    }

    @Test
    void deveLancarExcecaoQuandoCadastroNaoForEncontrado() {

        when(requisicao.cadastroId())
                .thenReturn(cadastroId);

        when(cadastroGateway.buscarPorId(cadastroId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.preencherEndereco(requisicao)
                );

        assertEquals(
                "Não foi encontrado um cadastro com esse cadastroId.",
                exception.getMessage()
        );

        verify(cadastroGateway).buscarPorId(cadastroId);
        verify(cadastroGateway, never()).salvar(any());
    }
}