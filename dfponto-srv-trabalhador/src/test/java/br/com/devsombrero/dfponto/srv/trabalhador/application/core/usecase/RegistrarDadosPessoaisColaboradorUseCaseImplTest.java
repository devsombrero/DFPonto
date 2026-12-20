package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarDadosPessoaisColaboradorUseCaseImplTest {

    private static final String ID = TrabalhadorFixture.CADASTRO_ID;

    @Mock
    private CadastroColaboradorGateway cadastroGateway;
    @Mock
    private ColaboradorGateway colaboradorGateway;

    private RegistrarDadosPessoaisColaboradorUseCaseImpl useCase;
    private CadastroColaborador cadastro;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarDadosPessoaisColaboradorUseCaseImpl(cadastroGateway, colaboradorGateway);
        cadastro = CadastroColaborador.criar();
        cadastro.setId(ID);
    }

    private RequisicaoDadosPessoais requisicao(Cpf cpf, PisPasep pis) {
        return new RequisicaoDadosPessoais(ID, "tenant-1", TrabalhadorFixture.NOME, null, cpf,
                null, pis, LocalDate.of(1990, 5, 20), Sexo.F, null, "Brasileira", null);
    }

    @Test
    void deveNormalizarDocumentosEAvancarParaContatos() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(cadastroGateway.salvar(cadastro)).thenReturn(cadastro);

        RetornoEtapaCadastro retorno = useCase.preencherDadosPessoais(
                requisicao(new Cpf("529.982.247-25"), new PisPasep("120.34567.89-9")));

        Colaborador colaborador = cadastro.getColaborador();
        assertThat(retorno).isEqualTo(new RetornoEtapaCadastro(ID, EtapaCadastro.CONTATOS));
        assertThat(colaborador.getNome()).isEqualTo(TrabalhadorFixture.NOME);
        assertThat(colaborador.getCpf().getCpf()).isEqualTo(TrabalhadorFixture.CPF);
        assertThat(colaborador.getPisPasep().getPisPasep()).isEqualTo(TrabalhadorFixture.PIS);
        assertThat(colaborador.getTenantId()).isEqualTo("tenant-1");
        assertThat(cadastro.getTenantId()).isEqualTo("tenant-1");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {" "})
    void pisNaoInformadoDeveSerIgnorado(String pis) {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(cadastroGateway.salvar(cadastro)).thenReturn(cadastro);

        useCase.preencherDadosPessoais(requisicao(new Cpf(TrabalhadorFixture.CPF), pis == null ? null : new PisPasep(pis)));

        assertThat(cadastro.getColaborador().getPisPasep()).isNull();
    }

    @Test
    void cpfJaCadastradoDeveLancar422() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(colaboradorGateway.existePorCpf(TrabalhadorFixture.CPF)).thenReturn(true);

        assertThatThrownBy(() -> useCase.preencherDadosPessoais(requisicao(new Cpf(TrabalhadorFixture.CPF), null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe um colaborador cadastrado com o CPF: " + TrabalhadorFixture.CPF);
        verify(cadastroGateway, never()).salvar(any());
    }

    @Test
    void documentosInvalidosDevemLancar400() {
        assertThatThrownBy(() -> useCase.preencherDadosPessoais(requisicao(null, null)))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("CPF é obrigatório");
        assertThatThrownBy(() -> useCase.preencherDadosPessoais(requisicao(new Cpf("123"), null)))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("CPF inválido: 123");
        assertThatThrownBy(() -> useCase.preencherDadosPessoais(
                requisicao(new Cpf(TrabalhadorFixture.CPF), new PisPasep("123"))))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("PIS/PASEP inválido: 123");
        assertThatThrownBy(() -> useCase.preencherDadosPessoais(null))
                .isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void cadastroInexistenteDeveLancar404() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.preencherDadosPessoais(requisicao(new Cpf(TrabalhadorFixture.CPF), null)))
                .isInstanceOf(EntidadeNotFoundException.class);
    }
}
