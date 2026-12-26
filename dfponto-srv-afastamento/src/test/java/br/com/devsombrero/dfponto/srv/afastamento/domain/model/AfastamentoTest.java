package br.com.devsombrero.dfponto.srv.afastamento.domain.model;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AfastamentoTest {

    private static Afastamento periodo(TipoAfastamento tipo, String inicio, String fim) {
        return AfastamentoFixture.afastamento("x", tipo, LocalDate.parse(inicio),
                fim == null ? null : LocalDate.parse(fim));
    }

    private static Afastamento periodo(String inicio, String fim) {
        return periodo(TipoAfastamento.AUXILIO_DOENCA, inicio, fim);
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
    void tiposComPrazoDevemExigirDataDeFimERespeitarLimite() {
        assertThatThrownBy(() -> periodo(TipoAfastamento.ATESTADO_MEDICO, "2026-01-05", null).validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim é obrigatória para ATESTADO_MEDICO");
        assertThatCode(() -> periodo(TipoAfastamento.ATESTADO_MEDICO, "2026-01-01", "2026-01-15").validarPeriodo())
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> periodo(TipoAfastamento.ATESTADO_MEDICO, "2026-01-01", "2026-01-16").validarPeriodo())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O afastamento ATESTADO_MEDICO permite no máximo 15 dia(s)");
        assertThatCode(() -> periodo(TipoAfastamento.OUTROS, "2026-01-01", "2026-12-31").validarPeriodo())
                .doesNotThrowAnyException();
        assertThat(TipoAfastamento.SERVICO_MILITAR.exigeDataFim()).isFalse();
        assertThat(TipoAfastamento.DOACAO_SANGUE.diasMaximos()).isEqualTo(1);
    }

    @Test
    void sobrepoeDeveCompararPeriodos() {
        Afastamento aberto = periodo("2026-01-05", null);
        Afastamento fechado = periodo("2026-01-05", "2026-01-10");
        assertThat(aberto.sobrepoe(periodo("2026-01-01", "2026-01-04"))).isFalse();
        assertThat(aberto.sobrepoe(periodo("2026-01-01", "2026-01-05"))).isTrue();
        assertThat(aberto.sobrepoe(periodo("2025-01-01", null))).isTrue();
        assertThat(fechado.sobrepoe(periodo("2026-01-11", null))).isFalse();
        assertThat(fechado.sobrepoe(periodo("2026-01-10", null))).isTrue();
    }

    @Test
    void mesclarDeveManterCamposAusentesEVinculo() {
        Afastamento atual = AfastamentoFixture.afastamentoSalvo();
        assertThat(atual.mesclar(AfastamentoFixture.alteracao(null, null, null))).isEqualTo(atual);

        LocalDate inicio = LocalDate.parse("2026-02-01");
        LocalDate fim = LocalDate.parse("2026-02-05");
        Afastamento mesclado = atual.mesclar(
                new Afastamento("outro", TipoAfastamento.OUTROS, inicio, fim, "A00", "Nova"));
        assertThat(mesclado).isEqualTo(new Afastamento(atual.id(), AfastamentoFixture.VINCULO_ID,
                TipoAfastamento.OUTROS, inicio, fim, "A00", "Nova", StatusAfastamento.ATIVO, null,
                atual.dataCriacao(), atual.dataAtualizacao()));
    }

    @Test
    void cancelarDeveGuardarMotivo() {
        Afastamento atual = AfastamentoFixture.afastamentoSalvo();
        assertThat(atual.ativo()).isTrue();
        Afastamento cancelado = atual.cancelar("  Erro de lançamento ");
        assertThat(cancelado.ativo()).isFalse();
        assertThat(cancelado.status()).isEqualTo(StatusAfastamento.CANCELADO);
        assertThat(cancelado.motivoCancelamento()).isEqualTo("Erro de lançamento");
        assertThat(cancelado.dataInicio()).isEqualTo(atual.dataInicio());
    }
}
