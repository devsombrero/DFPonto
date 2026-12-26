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
class FeriasValidatorTest {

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

    private void outras(Ferias... ferias) {
        when(persistence.buscarPorVinculoId(FeriasFixture.VINCULO_ID)).thenReturn(List.of(ferias));
    }

    private void falha(Ferias ferias, String mensagem) {
        assertThatThrownBy(() -> new FeriasValidator(persistence).validar(ferias))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage(mensagem);
    }

    private void aceita(Ferias ferias) {
        assertThatCode(() -> new FeriasValidator(persistence).validar(ferias)).doesNotThrowAnyException();
    }

    @Test
    void deveIgnorarCanceladasAMesmaEOutroAquisitivo() {
        outras(FeriasFixture.canceladas("c", FeriasFixture.INICIO, 20),
                FeriasFixture.feriasSalvas(),
                new Ferias("o", FeriasFixture.VINCULO_ID, LocalDate.parse("2024-01-02"), LocalDate.parse("2026-03-01"),
                        30, 10, null, FeriasFixture.feriasSalvas().status(), null, null, null));
        aceita(FeriasFixture.feriasSalvas());
    }

    @Test
    void aquisitivoDeslocadoDeveLancar422() {
        outras(new Ferias("o", FeriasFixture.VINCULO_ID, LocalDate.parse("2025-01-03"), LocalDate.parse("2026-03-01"),
                10, 0, null, FeriasFixture.feriasSalvas().status(), null, null, null));
        falha(FeriasFixture.feriasNovas(), "O período aquisitivo informado se sobrepõe a outro período aquisitivo do vínculo");
    }

    @Test
    void sobreposicaoDeveLancar422() {
        outras(ferias("o", "2026-01-20", 5, 0));
        falha(FeriasFixture.feriasNovas(), "O período informado se sobrepõe a outras férias programadas do vínculo");
    }

    @Test
    void maisDeTresPeriodosDeveLancar422() {
        outras(ferias("a", "2026-01-05", 5, 0), ferias("b", "2026-02-01", 5, 0), ferias("c", "2026-02-15", 5, 0));
        falha(ferias(null, "2026-03-01", 5, 0), "O período aquisitivo permite no máximo 3 períodos de férias");
    }

    @Test
    void saldoDeTrintaDiasEAbonoDevemSerRespeitados() {
        outras(ferias("a", "2026-01-05", 14, 0), ferias("b", "2026-02-01", 10, 0));
        falha(ferias(null, "2026-03-01", 10, 0), "As férias do período aquisitivo passam de 30 dias, contando o abono: 34");
        outras(ferias("a", "2026-01-05", 14, 5));
        falha(ferias(null, "2026-03-01", 5, 6), "O abono pecuniário do período aquisitivo passa de 10 dias");
    }

    @Test
    void umDosTresPeriodosDeveTerQuatorzeDias() {
        outras(ferias("a", "2026-01-05", 10, 0), ferias("b", "2026-02-01", 10, 0));
        falha(ferias(null, "2026-03-01", 5, 0), "Um dos períodos de férias deve ter pelo menos 14 dias");
        outras(ferias("a", "2026-01-05", 10, 10));
        falha(ferias(null, "2026-03-01", 10, 0), "Um dos períodos de férias deve ter pelo menos 14 dias");
        outras(ferias("a", "2026-01-05", 14, 0), ferias("b", "2026-02-01", 5, 0));
        aceita(ferias(null, "2026-03-01", 5, 0));
        outras(ferias("a", "2026-01-05", 5, 0), ferias("b", "2026-02-01", 5, 0));
        aceita(ferias(null, "2026-03-01", 14, 0));
    }
}
