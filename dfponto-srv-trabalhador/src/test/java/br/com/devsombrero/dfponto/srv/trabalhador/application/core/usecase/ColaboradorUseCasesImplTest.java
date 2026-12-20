package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoAtualizacaoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColaboradorUseCasesImplTest {

    private static final String ID = TrabalhadorFixture.ID;

    @Mock
    private ColaboradorGateway gateway;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    private RequisicaoAtualizacaoColaborador atualizacao(Cpf cpf, PisPasep pis) {
        return new RequisicaoAtualizacaoColaborador("Maria Souza", null, cpf, null, pis, null, null, null,
                null, null, null, TrabalhadorFixture.endereco(), null, null, Status.INATIVO);
    }

    @Test
    void buscarPorIdDeveRetornarOuLancar404() {
        BuscarColaboradorPorIdUseCaseImpl useCase = new BuscarColaboradorPorIdUseCaseImpl(gateway);
        when(gateway.buscarPorId(ID)).thenReturn(Optional.of(TrabalhadorFixture.colaborador()));
        when(gateway.buscarPorId("x")).thenReturn(Optional.empty());

        assertThat(useCase.buscarPorId(ID).id()).isEqualTo(ID);
        assertThatThrownBy(() -> useCase.buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Colaborador não encontrado: x");
    }

    @Test
    void buscarPorFiltroDeveValidarPaginacao() {
        BuscarColaboradesViaFiltroUseCaseImpl useCase = new BuscarColaboradesViaFiltroUseCaseImpl(gateway);
        RequisicaoFiltroColaborador filtro = new RequisicaoFiltroColaborador(null, null, null, null, null, 0, 10);
        Paginado<Colaborador> pagina = new Paginado<>(List.of(), 0, 0, 0, 10);
        when(gateway.buscarPorFiltros(filtro)).thenReturn(pagina);

        assertThat(useCase.buscar(filtro)).isSameAs(pagina);
        assertThatThrownBy(() -> useCase.buscar(new RequisicaoFiltroColaborador(null, null, null, null, null, -1, 10)))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("A página não pode ser negativa");
        assertThatThrownBy(() -> useCase.buscar(new RequisicaoFiltroColaborador(null, null, null, null, null, 0, 0)))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("O tamanho da página deve ser maior que zero");
    }

    @Test
    void atualizarDeveValidarDocumentosEPublicarEvento() {
        AtualizarColaboradorUseCaseImpl useCase = new AtualizarColaboradorUseCaseImpl(gateway, eventoOutputPort, logger);
        when(gateway.buscarPorId(ID)).thenReturn(Optional.of(TrabalhadorFixture.colaborador()));
        when(gateway.atualizar(any())).thenReturn(TrabalhadorFixture.colaborador());

        assertThat(useCase.atualizar(ID, atualizacao(new Cpf("111.444.777-35"), new PisPasep(TrabalhadorFixture.PIS))).id())
                .isEqualTo(ID);

        ArgumentCaptor<Colaborador> alteracao = ArgumentCaptor.forClass(Colaborador.class);
        verify(gateway).atualizar(alteracao.capture());
        assertThat(alteracao.getValue().getId()).isEqualTo(ID);
        assertThat(alteracao.getValue().getNome()).isEqualTo("Maria Souza");
        assertThat(alteracao.getValue().getCpf().getCpf()).isEqualTo(TrabalhadorFixture.OUTRO_CPF);
        assertThat(alteracao.getValue().getPisPasep().getPisPasep()).isEqualTo(TrabalhadorFixture.PIS);
        assertThat(alteracao.getValue().getStatus()).isEqualTo(Status.INATIVO);
        verify(gateway).existePorCpfEIdDiferente(TrabalhadorFixture.OUTRO_CPF, ID);
        ArgumentCaptor<Evento<?>> evento = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo("TRABALHADOR_ATUALIZADO");
    }

    @Test
    void atualizarSemDocumentosNaoDeveValidarCpf() {
        AtualizarColaboradorUseCaseImpl useCase = new AtualizarColaboradorUseCaseImpl(gateway, eventoOutputPort, logger);
        when(gateway.buscarPorId(ID)).thenReturn(Optional.of(TrabalhadorFixture.colaborador()));
        when(gateway.atualizar(any())).thenReturn(TrabalhadorFixture.colaborador());

        useCase.atualizar(ID, atualizacao(null, null));
        useCase.atualizar(ID, atualizacao(new Cpf(), new PisPasep("")));
        useCase.atualizar(ID, atualizacao(new Cpf(" "), null));

        verify(gateway, never()).existePorCpfEIdDiferente(anyString(), anyString());
    }

    @Test
    void atualizarDeveRecusarCasosInvalidos() {
        AtualizarColaboradorUseCaseImpl useCase = new AtualizarColaboradorUseCaseImpl(gateway, eventoOutputPort, logger);
        when(gateway.buscarPorId(ID)).thenReturn(Optional.of(TrabalhadorFixture.colaborador()));
        when(gateway.buscarPorId("x")).thenReturn(Optional.empty());
        when(gateway.existePorCpfEIdDiferente(TrabalhadorFixture.OUTRO_CPF, ID)).thenReturn(true);

        assertThatThrownBy(() -> useCase.atualizar(ID, null)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.atualizar("x", atualizacao(null, null))).isInstanceOf(EntidadeNotFoundException.class);
        assertThatThrownBy(() -> useCase.atualizar(ID, atualizacao(new Cpf(TrabalhadorFixture.OUTRO_CPF), null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe outro colaborador cadastrado com o CPF: " + TrabalhadorFixture.OUTRO_CPF);
        verify(gateway, never()).atualizar(any());
    }

    @Test
    void apagarDevePublicarEventoOuLancar404() {
        ApagarColaboradorUseCaseImpl useCase = new ApagarColaboradorUseCaseImpl(gateway, eventoOutputPort, logger);
        when(gateway.buscarPorId(ID)).thenReturn(Optional.of(TrabalhadorFixture.colaborador()));
        when(gateway.buscarPorId("x")).thenReturn(Optional.empty());

        useCase.apagar(ID);

        verify(gateway).removerPorId(ID);
        ArgumentCaptor<Evento<?>> evento = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo("TRABALHADOR_REMOVIDO");
        assertThat(evento.getValue().id()).isEqualTo(ID);
        assertThatThrownBy(() -> useCase.apagar("x")).isInstanceOf(EntidadeNotFoundException.class);
    }
}
