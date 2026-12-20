package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.StatusCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinalizarCadastroColaboradorUseCaseImplTest {

    private static final String ID = TrabalhadorFixture.CADASTRO_ID;

    @Mock
    private CadastroColaboradorGateway cadastroGateway;
    @Mock
    private ColaboradorGateway colaboradorGateway;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    private FinalizarCadastroColaboradorUseCaseImpl useCase;
    private CadastroColaborador cadastro;

    @BeforeEach
    void setUp() {
        useCase = new FinalizarCadastroColaboradorUseCaseImpl(cadastroGateway, colaboradorGateway, eventoOutputPort, logger);
        Colaborador pendente = new Colaborador();
        pendente.setNome(TrabalhadorFixture.NOME);
        pendente.setCpf(new Cpf(TrabalhadorFixture.CPF));
        cadastro = CadastroColaborador.criar();
        cadastro.setId(ID);
        cadastro.setColaborador(pendente);
    }

    @Test
    void deveAtivarColaboradorRemoverCadastroEPublicarEvento() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(colaboradorGateway.salvar(cadastro.getColaborador())).thenAnswer(invocacao -> {
            Colaborador salvo = invocacao.getArgument(0);
            salvo.setId(TrabalhadorFixture.ID);
            return salvo;
        });

        RetornoEtapaCadastro retorno = useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, "foto.jpg"));

        assertThat(retorno).isEqualTo(new RetornoEtapaCadastro(TrabalhadorFixture.ID, EtapaCadastro.FINALIZADO));
        assertThat(cadastro.getStatus()).isEqualTo(StatusCadastro.CONCLUIDO);
        assertThat(cadastro.getColaborador().getStatus()).isEqualTo(Status.ATIVO);
        assertThat(cadastro.getColaborador().getFotoPerfil()).isEqualTo("foto.jpg");
        verify(cadastroGateway).removerPorId(ID);
        ArgumentCaptor<Evento<?>> evento = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo("TRABALHADOR_CRIADO");
        assertThat(evento.getValue().id()).isEqualTo(TrabalhadorFixture.ID);
        assertThat(((RetornoColaborador) evento.getValue().dados()).status()).isEqualTo(Status.ATIVO);
    }

    @Test
    void dadosPessoaisIncompletosDevemLancar422() {
        cadastro.getColaborador().setCpf(null);
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));

        assertThatThrownBy(() -> useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Os dados pessoais devem ser registrados antes da finalização do cadastro");

        cadastro.getColaborador().setCpf(new Cpf(TrabalhadorFixture.CPF));
        cadastro.getColaborador().setNome(null);
        assertThatThrownBy(() -> useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verify(colaboradorGateway, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void cpfCadastradoDuranteOFluxoDeveLancar422() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(colaboradorGateway.existePorCpf(TrabalhadorFixture.CPF)).thenReturn(true);

        assertThatThrownBy(() -> useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe um colaborador cadastrado com o CPF: " + TrabalhadorFixture.CPF);
        verify(cadastroGateway, never()).removerPorId(any());
    }

    @Test
    void cadastroInexistenteOuRequisicaoNulaDevemFalhar() {
        when(cadastroGateway.buscarPorId("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro("x", null)))
                .isInstanceOf(EntidadeNotFoundException.class);
        assertThatThrownBy(() -> useCase.finalizarCadastro(null))
                .isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void documentosDoRascunhoDevemSerRevalidadosENormalizados() {
        cadastro.getColaborador().setCpf(new Cpf("529.982.247-25"));
        cadastro.getColaborador().setPisPasep(new PisPasep("120.34567.89-9"));
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(colaboradorGateway.salvar(cadastro.getColaborador())).thenReturn(cadastro.getColaborador());

        useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null));

        assertThat(cadastro.getColaborador().getCpf().getCpf()).isEqualTo(TrabalhadorFixture.CPF);
        assertThat(cadastro.getColaborador().getPisPasep().getPisPasep()).isEqualTo(TrabalhadorFixture.PIS);
        verify(colaboradorGateway).existePorCpf(TrabalhadorFixture.CPF);
    }

    @Test
    void pisVazioNoRascunhoDeveSerIgnorado() {
        cadastro.getColaborador().setPisPasep(new PisPasep(" "));
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        when(colaboradorGateway.salvar(cadastro.getColaborador())).thenReturn(cadastro.getColaborador());

        useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null));

        assertThat(cadastro.getColaborador().getPisPasep().getPisPasep()).isEqualTo(" ");
    }

    @Test
    void documentosInvalidosNoRascunhoDevemLancar400() {
        when(cadastroGateway.buscarPorId(ID)).thenReturn(Optional.of(cadastro));
        cadastro.getColaborador().setPisPasep(new PisPasep("123"));

        assertThatThrownBy(() -> useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null)))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("PIS/PASEP inválido: 123");

        cadastro.getColaborador().setCpf(new Cpf("11111111111"));
        assertThatThrownBy(() -> useCase.finalizarCadastro(new RequisicaoFinalizacaoCadastro(ID, null)))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("CPF inválido: 11111111111");
        verify(colaboradorGateway, never()).salvar(any());
    }
}
