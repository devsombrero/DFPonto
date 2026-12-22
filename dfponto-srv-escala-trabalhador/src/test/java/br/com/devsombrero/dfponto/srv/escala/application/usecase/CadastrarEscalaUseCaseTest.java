package br.com.devsombrero.dfponto.srv.escala.application.usecase;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.CadastrarEscalaUseCase;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.SobreposicaoEscalaValidator;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarEscalaUseCaseTest {

    @Mock private EscalaPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private CadastrarEscalaUseCase useCase() {
        return new CadastrarEscalaUseCase(persistence, new ReferenciaValidator(referencias, logger),
                new SobreposicaoEscalaValidator(persistence), eventoOutputPort, logger);
    }

    private void referenciasAtivas() {
        when(referencias.buscar(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID, "M1", true)));
        when(referencias.buscar(TipoReferencia.JORNADA, EscalaFixture.JORNADA_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.JORNADA, EscalaFixture.JORNADA_ID, "Comercial", true)));
    }

    @Test
    void cadastrarDeveSalvarEPublicar() {
        referenciasAtivas();
        when(persistence.buscarPorVinculoId(EscalaFixture.VINCULO_ID)).thenReturn(List.of(
                EscalaFixture.escala("antiga", LocalDate.parse("2025-01-01"), LocalDate.parse("2026-01-04"))));
        when(persistence.salvar(EscalaFixture.escalaNova())).thenReturn(EscalaFixture.escalaSalva());

        RetornoEscala retorno = useCase().cadastrar(EscalaFixture.escalaNova());

        assertThat(retorno).isEqualTo(EscalaFixture.retornoEscala());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoEscala.ESCALA_CRIADA);
        assertThat(captor.getValue().id()).isEqualTo(EscalaFixture.ID);
    }

    @Test
    void requisicaoNulaDeveLancar400() {
        assertThatThrownBy(() -> useCase().cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Escala não pode ser nula");
        verifyNoInteractions(persistence, referencias, eventoOutputPort);
    }

    @Test
    void periodoInvalidoDeveLancar422() {
        Escala escala = new Escala(EscalaFixture.VINCULO_ID, EscalaFixture.JORNADA_ID,
                EscalaFixture.INICIO, EscalaFixture.INICIO.minusDays(1));
        assertThatThrownBy(() -> useCase().cadastrar(escala))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verifyNoInteractions(persistence, referencias);
    }

    @Test
    void vinculoIndisponivelDeveLancar422() {
        when(referencias.buscar(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().cadastrar(EscalaFixture.escalaNova()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: " + EscalaFixture.VINCULO_ID);
        verify(persistence, never()).salvar(any());
    }

    @Test
    void jornadaInexistenteDeveLancar422() {
        when(referencias.buscar(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID, "M1", true)));
        when(referencias.buscar(TipoReferencia.JORNADA, EscalaFixture.JORNADA_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().cadastrar(EscalaFixture.escalaNova()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Jornada não encontrada: " + EscalaFixture.JORNADA_ID);
    }

    @Test
    void periodoSobrepostoDeveLancar422() {
        referenciasAtivas();
        when(persistence.buscarPorVinculoId(EscalaFixture.VINCULO_ID)).thenReturn(List.of(
                EscalaFixture.escala("outra", LocalDate.parse("2025-06-01"), null)));
        assertThatThrownBy(() -> useCase().cadastrar(EscalaFixture.escalaNova()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O período informado se sobrepõe a outra escala do vínculo");
        verify(persistence, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }
}
