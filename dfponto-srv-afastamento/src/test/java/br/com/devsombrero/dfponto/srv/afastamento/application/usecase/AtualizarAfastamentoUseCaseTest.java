package br.com.devsombrero.dfponto.srv.afastamento.application.usecase;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.AtualizarAfastamentoUseCase;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.SobreposicaoAfastamentoValidator;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.TipoEventoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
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
class AtualizarAfastamentoUseCaseTest {

    private static final String ID = AfastamentoFixture.ID;
    private static final LocalDate FIM = LocalDate.parse("2026-06-30");

    @Mock private AfastamentoPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private AtualizarAfastamentoUseCase useCase() {
        return new AtualizarAfastamentoUseCase(persistence, new ReferenciaValidator(referencias, logger),
                new SobreposicaoAfastamentoValidator(persistence), eventoOutputPort, logger);
    }

    private void afastamentoExistente() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(AfastamentoFixture.afastamentoSalvo()));
    }

    private void vinculoAtivo() {
        when(referencias.buscar(TipoReferencia.VINCULO, AfastamentoFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, AfastamentoFixture.VINCULO_ID, "M1", true)));
    }

    private void salvarRetornandoEntrada() {
        when(persistence.buscarPorVinculoId(AfastamentoFixture.VINCULO_ID)).thenReturn(List.of(AfastamentoFixture.afastamentoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));
    }

    @Test
    void vinculoInativoSoPermiteAnteciparFim() {
        afastamentoExistente();
        salvarRetornandoEntrada();

        RetornoAfastamento retorno = useCase().atualizar(ID,
                AfastamentoFixture.alteracao(null, null, AfastamentoFixture.FIM.minusDays(1)));

        assertThat(retorno.dataFim()).isEqualTo(AfastamentoFixture.FIM.minusDays(1));
        verifyNoInteractions(referencias);
    }

    @Test
    void vinculoInativoNaoPermiteProrrogarOuMudarTipo() {
        afastamentoExistente();
        when(referencias.buscar(TipoReferencia.VINCULO, AfastamentoFixture.VINCULO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, AfastamentoFixture.FIM.plusDays(1))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: " + AfastamentoFixture.VINCULO_ID);
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(TipoAfastamento.OUTROS, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, AfastamentoFixture.FIM)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, new Afastamento(null, null, null, null, "A00", null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, new Afastamento(null, null, null, null, null, "Outra")))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, AfastamentoFixture.INICIO.minusDays(1), null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verify(persistence, never()).atualizar(any(), any());
    }

    @Test
    void afastamentoSemFimDeveValidarVinculoAoDefinirFim() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(
                AfastamentoFixture.afastamento(ID, TipoAfastamento.AUXILIO_DOENCA, AfastamentoFixture.INICIO, null)));
        vinculoAtivo();
        when(persistence.buscarPorVinculoId(AfastamentoFixture.VINCULO_ID)).thenReturn(List.of());
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        assertThat(useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, FIM)).dataFim()).isEqualTo(FIM);
        assertThat(useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, null)).dataFim()).isNull();
    }

    @Test
    void atualizarDeveMesclarSalvarEPublicar() {
        afastamentoExistente();
        vinculoAtivo();
        salvarRetornandoEntrada();

        RetornoAfastamento retorno = useCase().atualizar(ID,
                new Afastamento(AfastamentoFixture.VINCULO_ID, TipoAfastamento.OUTROS, null, FIM, null, "Ajuste"));

        assertThat(retorno.tipo()).isEqualTo(TipoAfastamento.OUTROS);
        assertThat(retorno.dataFim()).isEqualTo(FIM);
        assertThat(retorno.observacao()).isEqualTo("Ajuste");
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoAfastamento.AFASTAMENTO_ATUALIZADO);
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @Test
    void requisicaoNulaOuInexistenteDeveFalhar() {
        assertThatThrownBy(() -> useCase().atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Afastamento não pode ser nulo");
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, FIM)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Afastamento não encontrado: " + ID);
    }

    @Test
    void canceladoOuTrocaDeVinculoDeveLancar422() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(
                AfastamentoFixture.cancelado(ID, AfastamentoFixture.INICIO, AfastamentoFixture.FIM)));
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Afastamento cancelado não pode ser alterado");

        afastamentoExistente();
        Afastamento outroVinculo = new Afastamento("outro", null, null, null, null, null);
        assertThatThrownBy(() -> useCase().atualizar(ID, outroVinculo))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O vínculo do afastamento não pode ser alterado");
        verify(persistence, never()).atualizar(any(), any());
    }

    @Test
    void periodoInvalidoOuSobrepostoDeveLancar422() {
        afastamentoExistente();
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, AfastamentoFixture.INICIO.minusDays(1))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");

        vinculoAtivo();
        when(persistence.buscarPorVinculoId(AfastamentoFixture.VINCULO_ID)).thenReturn(List.of(
                AfastamentoFixture.afastamento("outro", TipoAfastamento.OUTROS, LocalDate.parse("2026-01-08"), LocalDate.parse("2026-01-09"))));
        assertThatThrownBy(() -> useCase().atualizar(ID, AfastamentoFixture.alteracao(null, null, LocalDate.parse("2026-01-08"))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O período informado se sobrepõe a outro afastamento ativo do vínculo");
        verifyNoInteractions(eventoOutputPort);
    }
}
