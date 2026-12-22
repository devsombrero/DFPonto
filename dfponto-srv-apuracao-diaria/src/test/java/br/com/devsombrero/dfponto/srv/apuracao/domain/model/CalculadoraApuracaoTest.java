package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.SituacaoApuracao;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.AGORA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.diaComercial;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.diaFolga;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.horarios;
import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraApuracaoTest {

    private static ApuracaoDiaria normal(String... batidas) {
        return CalculadoraApuracao.calcular(VINCULO_ID, DATA, diaComercial(DayOfWeek.MONDAY), 5,
                horarios(batidas), false, false, AGORA);
    }

    private static void saldo(ApuracaoDiaria apuracao, int trabalhados, int extras, int atraso, int saldo) {
        assertThat(apuracao.minutosTrabalhados()).isEqualTo(trabalhados);
        assertThat(apuracao.minutosExtras()).isEqualTo(extras);
        assertThat(apuracao.minutosAtraso()).isEqualTo(atraso);
        assertThat(apuracao.saldoMinutos()).isEqualTo(saldo);
    }

    @Test
    void jornadaCumpridaDeveTerSaldoZero() {
        ApuracaoDiaria apuracao = normal("13:00", "08:00", "17:00", "12:00");

        assertThat(apuracao.id()).isEqualTo(VINCULO_ID + "_2026-01-12");
        assertThat(apuracao.marcacoes()).containsExactlyElementsOf(horarios("08:00", "12:00", "13:00", "17:00"));
        assertThat(apuracao.situacao()).isEqualTo(SituacaoApuracao.NORMAL);
        assertThat(apuracao.minutosPrevistos()).isEqualTo(480);
        assertThat(apuracao.inconsistente()).isFalse();
        assertThat(apuracao.dataCalculo()).isEqualTo(AGORA);
        saldo(apuracao, 480, 0, 0, 0);
    }

    @Test
    void variacoesDentroDaToleranciaDevemSerIgnoradas() {
        saldo(normal("08:04", "12:00", "13:00", "17:03"), 479, 0, 0, 0);
    }

    @Test
    void variacoesAcimaDoLimiteDiarioDevemContarIntegralmente() {
        saldo(normal("08:05", "11:57", "13:03", "17:00"), 469, 0, 11, -11);
        saldo(normal("07:30", "12:00", "13:00", "17:00"), 510, 30, 0, 30);
    }

    @Test
    void quantidadeDiferenteDeMarcacoesNaoTemTolerancia() {
        saldo(normal("08:00", "17:00"), 540, 60, 0, 60);
    }

    @Test
    void marcacoesImparesDevemSerInconsistentes() {
        ApuracaoDiaria apuracao = normal("08:00", "12:00", "13:00");

        assertThat(apuracao.inconsistente()).isTrue();
        saldo(apuracao, 240, 0, 240, -240);
    }

    @Test
    void diaDeTrabalhoSemMarcacaoDeveSerFalta() {
        ApuracaoDiaria apuracao = normal();

        assertThat(apuracao.situacao()).isEqualTo(SituacaoApuracao.FALTA);
        assertThat(apuracao.inconsistente()).isFalse();
        saldo(apuracao, 0, 0, 480, -480);
    }

    @Test
    void folgaDeveConverterTrabalhoEmExtras() {
        ApuracaoDiaria apuracao = CalculadoraApuracao.calcular(VINCULO_ID, DATA, diaFolga(DayOfWeek.SUNDAY), 5,
                horarios("08:00", "10:00"), false, false, AGORA);

        assertThat(apuracao.situacao()).isEqualTo(SituacaoApuracao.FOLGA);
        assertThat(apuracao.minutosPrevistos()).isZero();
        saldo(apuracao, 120, 120, 0, 120);
    }

    @Test
    void feriasEAfastamentoDevemZerarPrevistoESaldo() {
        List<LocalTime> batidas = horarios("08:00", "10:00");
        ApuracaoDiaria ferias = CalculadoraApuracao.calcular(VINCULO_ID, DATA, diaComercial(DayOfWeek.MONDAY), 5,
                batidas, true, true, AGORA);
        ApuracaoDiaria afastado = CalculadoraApuracao.calcular(VINCULO_ID, DATA, diaComercial(DayOfWeek.MONDAY), 5,
                batidas, false, true, AGORA);

        assertThat(ferias.situacao()).isEqualTo(SituacaoApuracao.FERIAS);
        assertThat(afastado.situacao()).isEqualTo(SituacaoApuracao.AFASTADO);
        assertThat(ferias.minutosPrevistos()).isZero();
        saldo(ferias, 120, 0, 0, 0);
        saldo(afastado, 120, 0, 0, 0);
    }
}
