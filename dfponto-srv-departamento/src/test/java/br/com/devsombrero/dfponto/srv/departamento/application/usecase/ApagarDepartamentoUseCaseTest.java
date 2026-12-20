package br.com.devsombrero.dfponto.srv.departamento.application.usecase;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento.ApagarDepartamentoUseCase;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.TipoEventoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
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
class ApagarDepartamentoUseCaseTest {

    private static final String ID = DepartamentoFixture.ID;

    @Mock
    private DepartamentoPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private ApagarDepartamentoUseCase useCase;

    @Test
    void deveApagarEPublicarEvento() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(DepartamentoFixture.departamentoSalvo()));

        useCase.apagar(ID);

        verify(persistence).deletar(ID);
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoDepartamento.DEPARTAMENTO_REMOVIDO);
        assertThat(captor.getValue().dados()).isEqualTo(DepartamentoFixture.retornoDepartamento());
        verify(logger).info(ApagarDepartamentoUseCase.class, "Departamento excluído com sucesso: " + ID);
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.apagar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Departamento não encontrado: " + ID);

        verify(persistence, never()).deletar(anyString());
        verifyNoInteractions(eventoOutputPort);
    }
}
