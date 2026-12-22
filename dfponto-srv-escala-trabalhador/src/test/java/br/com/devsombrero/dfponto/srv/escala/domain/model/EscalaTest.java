package br.com.devsombrero.dfponto.srv.escala.domain.model;

import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EscalaTest {

    private static Escala periodo(String inicio, String fim) {
        return EscalaFixture.escala("x", LocalDate.parse(inicio), fim == null ? null : LocalDate.parse(fim));
    }

    @Test
    void periodoDeveTerFimNaoAnteriorAoInicio() {
        assertThatThrownBy(() -> periodo("2026-01-05", "2026-01-04").validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");
        assertThatCode(() -> periodo("2026-01-05", "2026-01-05").validarPeriodo()).doesNotThrowAnyException();
        assertThatCode(() -> periodo("2026-01-05", null).validarPeriodo()).doesNotThrowAnyException();
    }

    @Test
    void vigenteEmDeveConsiderarInicioEFim() {
        Escala fechada = periodo("2026-01-05", "2026-01-10");
        assertThat(fechada.vigenteEm(LocalDate.parse("2026-01-04"))).isFalse();
        assertThat(fechada.vigenteEm(LocalDate.parse("2026-01-05"))).isTrue();
        assertThat(fechada.vigenteEm(LocalDate.parse("2026-01-10"))).isTrue();
        assertThat(fechada.vigenteEm(LocalDate.parse("2026-01-11"))).isFalse();
        assertThat(periodo("2026-01-05", null).vigenteEm(LocalDate.parse("2030-01-01"))).isTrue();
    }

    @Test
    void sobrepoeDeveCompararPeriodos() {
        Escala aberta = periodo("2026-01-05", null);
        Escala fechada = periodo("2026-01-05", "2026-01-10");
        assertThat(aberta.sobrepoe(periodo("2026-01-01", "2026-01-04"))).isFalse();
        assertThat(aberta.sobrepoe(periodo("2026-01-01", "2026-01-05"))).isTrue();
        assertThat(aberta.sobrepoe(periodo("2025-01-01", null))).isTrue();
        assertThat(fechada.sobrepoe(periodo("2026-01-11", null))).isFalse();
        assertThat(fechada.sobrepoe(periodo("2026-01-10", null))).isTrue();
    }

    @Test
    void mesclarDeveManterCamposAusentesEVinculo() {
        Escala atual = EscalaFixture.escalaSalva();
        assertThat(atual.mesclar(EscalaFixture.alteracao(null, null, null))).isEqualTo(atual);

        LocalDate fim = LocalDate.parse("2026-12-31");
        Escala mesclada = atual.mesclar(new Escala("outro", "jornada-2", LocalDate.parse("2026-02-01"), fim));
        assertThat(mesclada).isEqualTo(new Escala(atual.id(), EscalaFixture.VINCULO_ID, "jornada-2",
                LocalDate.parse("2026-02-01"), fim, atual.dataCriacao(), atual.dataAtualizacao()));
    }
}
