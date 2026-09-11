package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDadosPessoaisUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarDadosPessoaisUseCaseImplTest {

    @Mock
    private CadastroColaboradorGateway cadastroGateway;

    @InjectMocks
    private RegistrarDadosPessoaisUseCaseImpl useCase;

    private RequisicaoDadosPessoais requisicao;

    @BeforeEach
    void setUp() {
        requisicao = new RequisicaoDadosPessoais(
                null,
                "tenant-1",
                "João da Silva",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "Brasileira",
                null
        );
    }

    @Test
    void deveRegistrarDadosPessoaisEAvancarParaEtapaContatos() {
        CadastroColaborador cadastroSalvo =
                CadastroColaborador.criar(
                        requisicao.tenantId(),
                        null
                );

        cadastroSalvo.setId("cadastro-123");
        cadastroSalvo.setEtapaAtual(EtapaCadastro.CONTATOS);

        when(cadastroGateway.salvar(any(CadastroColaborador.class)))
                .thenReturn(cadastroSalvo);

        RetornoEtapaCadastro retorno =
                useCase.preencherDadosPessoais(requisicao);

        ArgumentCaptor<CadastroColaborador> captor =
                ArgumentCaptor.forClass(CadastroColaborador.class);

        verify(cadastroGateway).salvar(captor.capture());

        CadastroColaborador cadastroCapturado =
                captor.getValue();

        assertThat(cadastroCapturado.getTenantId()).isEqualTo("tenant-1");
        assertThat(cadastroCapturado.getEtapaAtual()).isEqualTo(EtapaCadastro.CONTATOS);
        assertThat(retorno.cadastroId()).isEqualTo("cadastro-123");
        assertThat(retorno.etapaCadastro()).isEqualTo(EtapaCadastro.CONTATOS);
    }
}