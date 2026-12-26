package br.com.devsombrero.dfponto.srv.ferias.application.usecase;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.AtualizarFeriasUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.CadastrarFeriasUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.FeriasValidator;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarFeriasUseCaseTest {

    @Mock private FeriasPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private void vinculoAtivo() {
        when(referencias.buscar(TipoReferencia.VINCULO, FeriasFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, FeriasFixture.VINCULO_ID, "M1", true)));
    }

    private static Ferias ferias(String id, String inicio, int dias, int abono) {
        return FeriasFixture.ferias(id, LocalDate.parse(inicio), dias, abono);
    }

    private static final String ID = FeriasFixture.ID;

    private AtualizarFeriasUseCase useCase() {
        return new AtualizarFeriasUseCase(persistence, new ReferenciaValidator(referencias, logger),
                new FeriasValidator(persistence), eventoOutputPort, logger);
    }

    private void existente(Ferias ferias) {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(ferias));
    }

    private void salvarRetornandoEntrada() {
        when(persistence.buscarPorVinculoId(FeriasFixture.VINCULO_ID)).thenReturn(List.of(FeriasFixture.feriasSalvas()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));
    }

    @Test
    void vinculoInativoSoPermiteReduzir() {
        existente(FeriasFixture.feriasSalvas());
        salvarRetornandoEntrada();

        assertThat(useCase().atualizar(ID, FeriasFixture.alteracao(null, 15, null)).dias()).isEqualTo(15);
        assertThat(useCase().atualizar(ID, FeriasFixture.alteracao(null, null, 5)).diasAbono()).isEqualTo(5);
        verifyNoInteractions(referencias);
    }

    @Test
    void vinculoInativoNaoPermiteOutrasAlteracoes() {
        existente(FeriasFixture.feriasSalvas());
        when(referencias.buscar(TipoReferencia.VINCULO, FeriasFixture.VINCULO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: " + FeriasFixture.VINCULO_ID);
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(FeriasFixture.INICIO.plusDays(1), null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, new Ferias(null, LocalDate.parse("2025-01-01"), null, null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, new Ferias(null, null, null, 15, null, "Outra")))
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, 25, null)))
                .isInstanceOf(EntidadeUnprocessableException.class);

        existente(ferias(ID, "2026-01-05", 20, 0));
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, 15, 5)))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verify(persistence, never()).atualizar(any(), any());
    }

    @Test
    void atualizarDeveMesclarSalvarEPublicar() {
        existente(FeriasFixture.feriasSalvas());
        vinculoAtivo();
        salvarRetornandoEntrada();
        LocalDate inicio = LocalDate.parse("2026-02-02");

        RetornoFerias retorno = useCase().atualizar(ID,
                new Ferias(FeriasFixture.VINCULO_ID, null, inicio, 10, 0, "Ajuste"));

        assertThat(retorno.dataInicio()).isEqualTo(inicio);
        assertThat(retorno.dataFim()).isEqualTo(LocalDate.parse("2026-02-11"));
        assertThat(retorno.observacao()).isEqualTo("Ajuste");
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoFerias.FERIAS_ALTERADAS);
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @Test
    void requisicaoNulaOuInexistenteDeveFalhar() {
        assertThatThrownBy(() -> useCase().atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Férias não podem ser nulas");
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, 10, null)))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Férias não encontradas: " + ID);
    }

    @Test
    void canceladasOuTrocaDeVinculoDeveLancar422() {
        existente(FeriasFixture.canceladas(ID, FeriasFixture.INICIO, 20));
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Férias canceladas não podem ser alteradas");

        existente(FeriasFixture.feriasSalvas());
        assertThatThrownBy(() -> useCase().atualizar(ID, new Ferias("outro", null, null, null, null, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O vínculo das férias não pode ser alterado");
        verify(persistence, never()).atualizar(any(), any());
    }

    @Test
    void periodoInvalidoOuSobrepostoDeveLancar422() {
        existente(FeriasFixture.feriasSalvas());
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, 4, null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Férias devem ter de 5 a 30 dias");

        vinculoAtivo();
        when(persistence.buscarPorVinculoId(FeriasFixture.VINCULO_ID)).thenReturn(List.of(ferias("outra", "2026-01-26", 5, 0)));
        assertThatThrownBy(() -> useCase().atualizar(ID, FeriasFixture.alteracao(null, 22, 0)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O período informado se sobrepõe a outras férias programadas do vínculo");
        verifyNoInteractions(eventoOutputPort);
    }
}
