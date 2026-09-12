package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinalizarCadastroColaboradorUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    @Mock
    private ColaboradorGateway colaboradorGateway;

    private FinalizarCadastroColaboradorUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new FinalizarCadastroColaboradorUseCaseImpl(
                cadastroGateway,
                colaboradorGateway
        );
    }

    @Test
    void deveFinalizarCadastroComSucesso() {

        String cadastroId = "123";
        String urlFoto = "https://foto.com/perfil.jpg";

        Colaborador colaborador = new Colaborador();
        colaborador.setId("COL001");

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

        when(colaboradorGateway.salvar(colaborador))
                .thenReturn(colaborador);

        RetornoEtapaCadastro retorno =
                useCase.finalizarCadastro(requisicao);

        assertNotNull(retorno);
        assertEquals("COL001", retorno.cadastroId());
        assertEquals(
                EtapaCadastro.FINALIZADO,
                retorno.etapaCadastro()
        );

        verify(colaboradorGateway)
                .salvar(colaborador);

        verify(cadastroGateway)
                .removerPorId(cadastroId);
    }

    @Test
    void devePreencherFotoPerfil() {

        String urlFoto = "https://foto.com/perfil.jpg";

        Colaborador colaborador = new Colaborador();
        colaborador.setId("COL001");

        CadastroColaborador cadastro = new CadastroColaborador();
        cadastro.setId("123");
        cadastro.setColaborador(colaborador);

        when(cadastroGateway.buscarPorId("123"))
                .thenReturn(Optional.of(cadastro));

        when(colaboradorGateway.salvar(any()))
                .thenReturn(colaborador);

        useCase.finalizarCadastro(
                new RequisicaoFinalizacaoCadastro(
                        "123",
                        urlFoto
                )
        );

        assertEquals(
                urlFoto,
                cadastro.getColaborador()
                        .getFotoPerfil()
        );
    }

    @Test
    void deveMarcarCadastroComoFinalizado() {

        Colaborador colaborador = new Colaborador();
        colaborador.setId("COL001");

        CadastroColaborador cadastro = new CadastroColaborador();
        cadastro.setId("123");
        cadastro.setColaborador(colaborador);

        when(cadastroGateway.buscarPorId("123"))
                .thenReturn(Optional.of(cadastro));

        when(colaboradorGateway.salvar(any()))
                .thenReturn(colaborador);

        useCase.finalizarCadastro(
                new RequisicaoFinalizacaoCadastro(
                        "123",
                        "foto"
                )
        );

        assertEquals(
                EtapaCadastro.FINALIZADO,
                cadastro.getEtapaAtual()
        );
    }

    @Test
    void deveSalvarColaboradorAntesDeRemoverCadastro() {

        Colaborador colaborador = new Colaborador();
        colaborador.setId("COL001");

        CadastroColaborador cadastro = new CadastroColaborador();
        cadastro.setId("123");
        cadastro.setColaborador(colaborador);

        when(cadastroGateway.buscarPorId("123"))
                .thenReturn(Optional.of(cadastro));

        when(colaboradorGateway.salvar(any()))
                .thenReturn(colaborador);

        useCase.finalizarCadastro(
                new RequisicaoFinalizacaoCadastro(
                        "123",
                        "foto"
                )
        );

        InOrder inOrder = inOrder(
                colaboradorGateway,
                cadastroGateway
        );

        inOrder.verify(colaboradorGateway)
                .salvar(any());

        inOrder.verify(cadastroGateway)
                .removerPorId("123");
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

        verifyNoInteractions(
                cadastroGateway,
                colaboradorGateway
        );
    }

    @Test
    void deveLancarExcecaoQuandoCadastroNaoForEncontrado() {

        when(cadastroGateway.buscarPorId("123"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.finalizarCadastro(
                                new RequisicaoFinalizacaoCadastro(
                                        "123",
                                        "foto"
                                )
                        )
                );

        assertEquals(
                "Não foi encontrado um cadastro com esse cadastroId.",
                exception.getMessage()
        );

        verify(cadastroGateway)
                .buscarPorId("123");

        verifyNoInteractions(colaboradorGateway);

        verify(cadastroGateway, never())
                .removerPorId(any());
    }

    @Test
    void naoDeveRemoverCadastroQuandoSalvarColaboradorFalhar() {

        Colaborador colaborador = new Colaborador();

        CadastroColaborador cadastro = new CadastroColaborador();
        cadastro.setId("123");
        cadastro.setColaborador(colaborador);

        when(cadastroGateway.buscarPorId("123"))
                .thenReturn(Optional.of(cadastro));

        when(colaboradorGateway.salvar(any()))
                .thenThrow(
                        new RuntimeException("Erro ao salvar")
                );

        assertThrows(
                RuntimeException.class,
                () -> useCase.finalizarCadastro(
                        new RequisicaoFinalizacaoCadastro(
                                "123",
                                "foto"
                        )
                )
        );

        verify(cadastroGateway, never())
                .removerPorId(any());
    }
}