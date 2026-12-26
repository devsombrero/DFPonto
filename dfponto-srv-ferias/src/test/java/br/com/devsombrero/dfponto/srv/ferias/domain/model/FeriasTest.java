package br.com.devsombrero.dfponto.srv.ferias.domain.model;

import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeriasTest {

    private static Ferias ferias(String inicio, int dias, int abono) {
        return FeriasFixture.ferias("x", LocalDate.parse(inicio), dias, abono);
    }

    @Test
    void datasDerivadasDevemSerCalculadas() {
        Ferias ferias = FeriasFixture.feriasSalvas();
        assertThat(ferias.periodoAquisitivoFim()).isEqualTo(LocalDate.parse("2026-01-01"));
        assertThat(ferias.dataFim()).isEqualTo(FeriasFixture.FIM);
        assertThat(ferias.diasConsumidos()).isEqualTo(30);
        assertThat(ferias.programada()).isTrue();
    }

    @Test
    void validarPeriodoDeveAplicarLimitesDaClt() {
        assertThatCode(() -> ferias("2026-01-02", 5, 0).validarPeriodo()).doesNotThrowAnyException();
        assertThatCode(() -> ferias("2026-01-02", 30, 10).validarPeriodo()).doesNotThrowAnyException();
        assertThatThrownBy(() -> ferias("2026-01-02", 4, 0).validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Férias devem ter de 5 a 30 dias");
        assertThatThrownBy(() -> ferias("2026-01-02", 31, 0).validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> ferias("2026-01-02", 10, -1).validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O abono pecuniário deve ter de 0 a 10 dias");
        assertThatThrownBy(() -> ferias("2026-01-02", 10, 11).validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class);
        assertThatThrownBy(() -> ferias("2026-01-01", 10, 0).validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("As férias só podem começar após o fim do período aquisitivo (2026-01-01)");
    }

    @Test
    void sobrepoeEMesmoAquisitivoDevemCompararPeriodos() {
        Ferias base = ferias("2026-02-01", 10, 0);
        assertThat(base.sobrepoe(ferias("2026-01-27", 5, 0))).isFalse();
        assertThat(base.sobrepoe(ferias("2026-01-28", 5, 0))).isTrue();
        assertThat(base.sobrepoe(ferias("2026-02-10", 5, 0))).isTrue();
        assertThat(base.sobrepoe(ferias("2026-02-11", 5, 0))).isFalse();
        assertThat(base.mesmoPeriodoAquisitivo(FeriasFixture.feriasSalvas())).isTrue();
        assertThat(base.mesmoPeriodoAquisitivo(new Ferias("v", LocalDate.parse("2026-01-02"),
                LocalDate.parse("2027-02-01"), 10, 0, null))).isFalse();
    }

    @Test
    void aquisitivoConflitanteDeveDetectarPeriodosDeslocados() {
        Ferias base = FeriasFixture.feriasSalvas();
        assertThat(base.aquisitivoConflitante(base)).isFalse();
        assertThat(base.aquisitivoConflitante(aquisitivo("2025-01-03"))).isTrue();
        assertThat(base.aquisitivoConflitante(aquisitivo("2026-01-02"))).isFalse();
        assertThat(base.aquisitivoConflitante(aquisitivo("2024-01-02"))).isFalse();
    }

    private static Ferias aquisitivo(String inicio) {
        return new Ferias("v", LocalDate.parse(inicio), LocalDate.parse("2027-06-01"), 10, 0, null);
    }

    @Test
    void comAbonoPadraoDeveAssumirZero() {
        Ferias semAbono = new Ferias("v", FeriasFixture.AQUISITIVO, FeriasFixture.INICIO, 10, null, null);
        assertThat(semAbono.comAbonoPadrao().diasAbono()).isZero();
        Ferias comAbono = FeriasFixture.feriasNovas();
        assertThat(comAbono.comAbonoPadrao()).isSameAs(comAbono);
    }

    @Test
    void mesclarDeveManterCamposAusentesEVinculo() {
        Ferias atual = FeriasFixture.feriasSalvas();
        assertThat(atual.mesclar(FeriasFixture.alteracao(null, null, null))).isEqualTo(atual);

        LocalDate aquisitivo = LocalDate.parse("2026-01-02");
        LocalDate inicio = LocalDate.parse("2027-02-01");
        Ferias mesclada = atual.mesclar(new Ferias("outro", aquisitivo, inicio, 15, 5, "Inverno"));
        assertThat(mesclada).isEqualTo(new Ferias(atual.id(), FeriasFixture.VINCULO_ID, aquisitivo, inicio, 15, 5,
                "Inverno", StatusFerias.PROGRAMADA, null, atual.dataCriacao(), atual.dataAtualizacao()));
    }

    @Test
    void cancelarDeveGuardarMotivo() {
        Ferias canceladas = FeriasFixture.feriasSalvas().cancelar("  Erro de lançamento ");
        assertThat(canceladas.programada()).isFalse();
        assertThat(canceladas.status()).isEqualTo(StatusFerias.CANCELADA);
        assertThat(canceladas.motivoCancelamento()).isEqualTo("Erro de lançamento");
    }
}
