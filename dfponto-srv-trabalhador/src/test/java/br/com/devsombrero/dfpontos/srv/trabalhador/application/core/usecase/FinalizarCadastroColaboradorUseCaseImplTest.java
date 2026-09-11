package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinalizarCadastroColaboradorUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    private FinalizarCadastroColaboradorUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new FinalizarCadastroColaboradorUseCaseImpl(
                cadastroGateway
        );
    }

    @Test
    void deveFinalizarCadastroComSucesso() {
        // Arrange
        String cadastroId = "123";
        String urlFoto = "https://foto.com/perfil.jpg";

        Colaborador colaborador = new Colaborador();
        CadastroColaborador cadastro = new CadastroColaborador();

        cadastro.setId(cadastroId);
        cadastro.setColaborador(colaborador);

        RequisicaoFinalizacaoCadastro requisicao =
                new RequisicaoFinalizacaoCadastro(
                        cadastroId,
                        urlFoto
                );

        when(cadastroGateway.buscarPorId(cadastroId))
                .thenReturn(Optional.of(cadastro));

        when(cadastroGateway.salvar(any(CadastroColaborador.class)))
                .thenReturn(cadastro);

        // Act
        RetornoEtapaCadastro retorno =
                useCase.finalizarCadastro(requisicao);

        // Assert
        assertNotNull(retorno);
        assertEquals(cadastroId, retorno.cadastroId());
        assertEquals(
                EtapaCadastro.FINALIZADO,
                retorno.etapaCadastro()
        );

        assertEquals(
                urlFoto,
                cadastro.getColaborador().getFotoPerfil()
        );

        verify(cadastroGateway).buscarPorId(cadastroId);
        verify(cadastroGateway).salvar(cadastro);
    }

    @Test
    void deveLancarExcecaoQuandoRequisicaoForNula() {
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.finalizarCadastro(null)
                );

        assertEquals(
                "Requisição de finalização não pode ser nula",
                exception.getMessage()
        );

        verifyNoInteractions(cadastroGateway);
    }

    @Test
    void deveLancarExcecaoQuandoCadastroNaoForEncontrado() {
        // Arrange
        RequisicaoFinalizacaoCadastro requisicao =
                new RequisicaoFinalizacaoCadastro(
                        "123",
                        "https://foto.com/perfil.jpg"
                );

        when(cadastroGateway.buscarPorId("123"))
                .thenReturn(Optional.empty());

        // Act + Assert
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.finalizarCadastro(requisicao)
                );

        assertEquals(
                "Não foi encontrado um cadastro com esse cadastroId.",
                exception.getMessage()
        );

        verify(cadastroGateway).buscarPorId("123");
        verify(cadastroGateway, never())
                .salvar(any());
    }
}