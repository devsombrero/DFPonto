package br.com.devsombrero.dfponto.srv.cargo.application.usecase;

import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo.ApagarCargoUseCase;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.TipoEventoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApagarCargoUseCaseTest {

    private static final String ID = CargoFixture.ID;

    @Mock
    private CargoPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private ApagarCargoUseCase useCase;

    @Test
    void deveApagarEPublicarEvento() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(CargoFixture.cargoSalvo()));

        useCase.apagar(ID);

        verify(persistence).deletar(ID);
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoCargo.CARGO_REMOVIDO);
        assertThat(captor.getValue().dados()).isEqualTo(CargoFixture.retornoCargo());
        verify(logger).info(ApagarCargoUseCase.class, "Cargo excluído com sucesso: " + ID);
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.apagar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Cargo não encontrado: " + ID);

        verify(persistence, never()).deletar(anyString());
        verifyNoInteractions(eventoOutputPort);
    }
}
