package br.com.devsombrero.dfponto.srv.cargo.application.usecase;

import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo.AtualizarCargoUseCase;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.TipoEventoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarCargoUseCaseTest {

    private static final String ID = CargoFixture.ID;

    @Mock
    private CargoPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private AtualizarCargoUseCase useCase;

    @Test
    void deveAtualizarComNomeEPublicarEvento() {
        Cargo alteracao = CargoFixture.cargoNovo();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(CargoFixture.cargoSalvo()));
        when(persistence.existePorNomeEIdDiferente(CargoFixture.NOME, ID)).thenReturn(false);
        when(persistence.atualizar(ID, alteracao)).thenReturn(CargoFixture.cargoSalvo());

        RetornoCargo retorno = useCase.atualizar(ID, alteracao);

        assertThat(retorno).isEqualTo(CargoFixture.retornoCargo());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoCargo.CARGO_ATUALIZADO);
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void deveAtualizarSemNomeSemVerificarDuplicidade(String nome) {
        Cargo alteracao = new Cargo(nome, null, null, "Sênior", null);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(CargoFixture.cargoSalvo()));
        when(persistence.atualizar(ID, alteracao)).thenReturn(CargoFixture.cargoSalvo());

        useCase.atualizar(ID, alteracao);

        verify(persistence, never()).existePorNomeEIdDiferente(anyString(), anyString());
        verify(eventoOutputPort).publicar(any());
    }

    @Test
    void deveRecusarCargoNulo() {
        assertThatThrownBy(() -> useCase.atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Cargo não pode ser nulo");

        verifyNoInteractions(persistence, eventoOutputPort);
    }

    @Test
    void deveRecusarCargoInexistente() {
        Cargo alteracao = CargoFixture.cargoNovo();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Cargo não encontrado: " + ID);

        verify(persistence, never()).atualizar(anyString(), any());
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void deveRecusarNomeDeOutroCargo() {
        Cargo alteracao = CargoFixture.cargoNovo();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(CargoFixture.cargoSalvo()));
        when(persistence.existePorNomeEIdDiferente(CargoFixture.NOME, ID)).thenReturn(true);

        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe outro cargo cadastrado com o nome: " + CargoFixture.NOME);

        verify(persistence, never()).atualizar(anyString(), any());
        verifyNoInteractions(eventoOutputPort);
    }
}
