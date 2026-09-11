package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import static org.junit.jupiter.api.Assertions.*;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Documentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrarDocumentosColaboradorUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    @InjectMocks
    private RegistrarDocumentosColaboradorUseCaseImpl useCase;

    private RequisicaoDocumentos requisicao;
    private CadastroColaborador cadastro;
    private String cadastroId;

    @BeforeEach
    void setup() {
        cadastroId = "CAD-123456";

        requisicao = mock(RequisicaoDocumentos.class);
        cadastro = mock(CadastroColaborador.class);
    }

    @Test
    void devePreencherDocumentosComSucesso() {

        Documentos documentos = new Documentos();
        documentos.setCtpsNumero("123456");
        documentos.setCtpsSerie("001");

        Colaborador colaborador = mock(Colaborador.class);

        when(requisicao.cadastroId()).thenReturn(cadastroId);
        when(requisicao.documentos()).thenReturn(documentos);

        when(cadastro.getColaborador()).thenReturn(colaborador);

        when(cadastroGateway.buscarPorId(cadastroId))
                .thenReturn(Optional.of(cadastro));

        when(cadastroGateway.salvar(cadastro))
                .thenReturn(cadastro);

        when(cadastro.getId())
                .thenReturn(cadastroId);

        when(cadastro.getEtapaAtual())
                .thenReturn(EtapaCadastro.FOTO);

        RetornoEtapaCadastro retorno =
                useCase.preencherDocumentos(requisicao);

        assertNotNull(retorno);
        assertEquals(cadastroId, retorno.cadastroId());
        assertEquals(
                EtapaCadastro.FOTO,
                retorno.etapaCadastro()
        );

        verify(cadastroGateway).buscarPorId(cadastroId);
        verify(colaborador).setDocumentos(documentos);
        verify(cadastro).avancarPara(EtapaCadastro.FOTO);
        verify(cadastroGateway).salvar(cadastro);
    }

    @Test
    void deveLancarExcecaoQuandoRequisicaoForNula() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> useCase.preencherDocumentos(null)
                );

        assertEquals(
                "Documentos não podem ser nulos",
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
                        () -> useCase.preencherDocumentos(requisicao)
                );

        assertEquals(
                "Não foi encontrado um cadastro com esse cadastroId.",
                exception.getMessage()
        );

        verify(cadastroGateway).buscarPorId(cadastroId);
        verify(cadastroGateway, never()).salvar(any());
    }
}