package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Contatos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrarContatosColaboradorUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    @InjectMocks
    private RegistrarContatosColaboradorUseCaseImpl useCase;

    @Test
    void devePreencherContatosEAvancarParaEtapaEndereco() {

        Contatos contatos = new Contatos(
                "joao@empresa.com",
                "joao@gmail.com",
                "81999999999",
                "8133333333"
        );

        RequisicaoContatos requisicao =
                new RequisicaoContatos(
                        "cadastro-123",
                        contatos
                );

        Colaborador colaborador = new Colaborador();

        CadastroColaborador cadastro =
                CadastroColaborador.criar(
                        "tenant-1",
                        colaborador
                );

        cadastro.setId("cadastro-123");

        when(cadastroGateway.buscarPorId("cadastro-123"))
                .thenReturn(Optional.of(cadastro));

        when(cadastroGateway.salvar(any(CadastroColaborador.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RetornoEtapaCadastro retorno =
                useCase.preencherContatos(requisicao);

        ArgumentCaptor<CadastroColaborador> captor =
                ArgumentCaptor.forClass(CadastroColaborador.class);

        verify(cadastroGateway).salvar(captor.capture());

        CadastroColaborador cadastroSalvo =
                captor.getValue();

        assertThat(
                cadastroSalvo.getColaborador().getContatos()
        ).isEqualTo(contatos);

        assertThat(
                cadastroSalvo.getEtapaAtual()
        ).isEqualTo(EtapaCadastro.ENDERECOS);

        assertThat(
                retorno.cadastroId()
        ).isEqualTo("cadastro-123");

        assertThat(
                retorno.etapaCadastro()
        ).isEqualTo(EtapaCadastro.ENDERECOS);
    }
}