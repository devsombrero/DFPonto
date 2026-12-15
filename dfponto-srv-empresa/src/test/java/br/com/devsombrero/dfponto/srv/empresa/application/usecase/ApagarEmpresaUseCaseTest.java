package br.com.devsombrero.dfponto.srv.empresa.application.usecase;

import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa.ApagarEmpresaUseCase;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.TipoEventoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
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
class ApagarEmpresaUseCaseTest {

    private static final String ID = EmpresaFixture.ID;

    @Mock
    private EmpresaPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private ApagarEmpresaUseCase useCase;

    @Test
    void deveApagarEPublicarEvento() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EmpresaFixture.empresaSalva()));

        useCase.apagar(ID);

        verify(persistence).deletar(ID);
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoEmpresa.EMPRESA_REMOVIDA);
        assertThat(captor.getValue().dados()).isEqualTo(EmpresaFixture.retornoEmpresa());
        verify(logger).info(ApagarEmpresaUseCase.class, "Empresa excluída com sucesso: " + ID);
    }

    @Test
    void deveLancarQuandoNaoEncontrada() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.apagar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Empresa não encontrada: " + ID);

        verify(persistence, never()).deletar(anyString());
        verifyNoInteractions(eventoOutputPort);
    }
}
