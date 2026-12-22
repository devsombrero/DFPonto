package br.com.devsombrero.dfponto.srv.escala.application.usecase;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.AtualizarEscalaUseCase;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.SobreposicaoEscalaValidator;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarEscalaUseCaseTest {

    private static final String ID = EscalaFixture.ID;
    private static final LocalDate FIM = LocalDate.parse("2026-06-30");

    @Mock private EscalaPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private AtualizarEscalaUseCase useCase() {
        return new AtualizarEscalaUseCase(persistence, new ReferenciaValidator(referencias, logger),
                new SobreposicaoEscalaValidator(persistence), eventoOutputPort, logger);
    }

    private void escalaExistente() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EscalaFixture.escalaSalva()));
    }

    private void vinculoAtivo() {
        when(referencias.buscar(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, EscalaFixture.VINCULO_ID, "M1", true)));
    }

    @Test
    void vinculoInativoSoPermiteEncerrarEscala() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EscalaFixture.escala(ID, EscalaFixture.INICIO, FIM)));
        when(persistence.buscarPorVinculoId(EscalaFixture.VINCULO_ID)).thenReturn(List.of());
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        assertThat(useCase().atualizar(ID, EscalaFixture.alteracao(null, null, FIM.minusDays(10))).dataFim())
                .isEqualTo(FIM.minusDays(10));
        assertThat(useCase().atualizar(ID, EscalaFixture.alteracao(EscalaFixture.JORNADA_ID, EscalaFixture.INICIO, FIM.minusDays(5))).dataFim())
                .isEqualTo(FIM.minusDays(5));
        assertThat(useCase().atualizar(ID, EscalaFixture.alteracao(null, null, null)).dataFim()).isEqualTo(FIM);
        verifyNoInteractions(referencias);

        String mensagem = "Vínculo não encontrado ou inativo: " + EscalaFixture.VINCULO_ID;
        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao(null, null, FIM.plusDays(10))))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao(null, EscalaFixture.INICIO.plusDays(1), null)))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
    }

    @Test
    void vinculoInativoNaoPermiteManterEscalaSemFim() {
        escalaExistente();

        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao(null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: " + EscalaFixture.VINCULO_ID);
    }

    @Test
    void atualizarDeveMesclarSalvarEPublicar() {
        escalaExistente();
        when(persistence.buscarPorVinculoId(EscalaFixture.VINCULO_ID)).thenReturn(List.of(
                EscalaFixture.escalaSalva(), EscalaFixture.escala("seguinte", FIM.plusDays(1), null)));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoEscala retorno = useCase().atualizar(ID, new Escala(EscalaFixture.VINCULO_ID, null, null, FIM));

        assertThat(retorno.dataFim()).isEqualTo(FIM);
        assertThat(retorno.jornadaId()).isEqualTo(EscalaFixture.JORNADA_ID);
        verifyNoInteractions(referencias);
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoEscala.ESCALA_ATUALIZADA);
    }

    @Test
    void novaJornadaDeveSerValidada() {
        escalaExistente();
        vinculoAtivo();
        when(referencias.buscar(TipoReferencia.JORNADA, "jornada-2"))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.JORNADA, "jornada-2", "12x36", true)));
        when(persistence.buscarPorVinculoId(EscalaFixture.VINCULO_ID)).thenReturn(List.of());
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        assertThat(useCase().atualizar(ID, EscalaFixture.alteracao("jornada-2", null, null)).jornadaId())
                .isEqualTo("jornada-2");
    }

    @Test
    void jornadaInexistenteDeveLancar422() {
        escalaExistente();
        vinculoAtivo();
        when(referencias.buscar(TipoReferencia.JORNADA, "jornada-2")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao("jornada-2", null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Jornada não encontrada: jornada-2");
        verify(persistence, never()).atualizar(any(), any());
    }

    @Test
    void requisicaoNulaOuInexistenteDeveFalhar() {
        assertThatThrownBy(() -> useCase().atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao(null, null, FIM)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Escala não encontrada: " + ID);
    }

    @Test
    void trocarVinculoDeveLancar422() {
        escalaExistente();
        assertThatThrownBy(() -> useCase().atualizar(ID, new Escala("outro", null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O vínculo da escala não pode ser alterado");
    }

    @Test
    void periodoInvalidoOuSobrepostoDeveLancar422() {
        escalaExistente();
        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao(null, null, EscalaFixture.INICIO.minusDays(1))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");
        when(persistence.buscarPorVinculoId(EscalaFixture.VINCULO_ID)).thenReturn(List.of(
                EscalaFixture.escala("seguinte", FIM, null)));
        assertThatThrownBy(() -> useCase().atualizar(ID, EscalaFixture.alteracao(null, null, FIM)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O período informado se sobrepõe a outra escala do vínculo");
        verifyNoInteractions(eventoOutputPort);
    }
}
