package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StartCadastroColaboradorUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    @InjectMocks
    private StartCadastroColaboradorUseCaseImpl useCase;

    @Test
    void deveIniciarCadastro() {

        CadastroColaborador cadastro =
                CadastroColaborador.criar();

        cadastro.setId("cadastro-123");

        when(cadastroGateway.salvar(any(CadastroColaborador.class)))
                .thenReturn(cadastro);

        RetornoEtapaCadastro retorno =
                useCase.executar();

        verify(cadastroGateway).salvar(any(CadastroColaborador.class));

        assertEquals(
                "cadastro-123",
                retorno.cadastroId()
        );

        assertEquals(
                cadastro.getEtapaAtual(),
                retorno.etapaCadastro()
        );
    }
}