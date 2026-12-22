package br.com.devsombrero.dfponto.srv.jornada.domain.model;

import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;
import org.junit.jupiter.api.Test;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SUNDAY;
import static br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture.dia;
import static br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture.h;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiaJornadaTest {

    private static void falha(DiaJornada dia, String mensagem) {
        assertThatThrownBy(dia::validar)
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage(mensagem + ": " + dia.diaSemana());
    }

    private static void valido(DiaJornada dia) {
        assertThatCode(dia::validar).doesNotThrowAnyException();
    }

    @Test
    void deveCalcularCargaEIntervalo() {
        DiaJornada oitoHoras = dia(MONDAY, "08:00", "12:00", "13:00", "17:00");
        DiaJornada quatroHoras = dia(MONDAY, "08:00", null, null, "12:00");
        DiaJornada folga = DiaJornada.deFolga(SUNDAY);

        assertThat(oitoHoras.minutosIntervalo()).isEqualTo(60);
        assertThat(oitoHoras.cargaMinutos()).isEqualTo(480);
        assertThat(quatroHoras.minutosIntervalo()).isZero();
        assertThat(quatroHoras.cargaMinutos()).isEqualTo(240);
        assertThat(folga.folga()).isTrue();
        assertThat(folga.cargaMinutos()).isZero();
        valido(oitoHoras);
        valido(quatroHoras);
        valido(folga);
        valido(dia(MONDAY, "08:00", "10:00", "10:15", "13:15"));
    }

    @Test
    void folgaNaoPodeTerHorarios() {
        falha(new DiaJornada(SUNDAY, true, h("08:00"), null, null, null), "Dia de folga não pode ter horários");
    }

    @Test
    void horariosComSegundosDevemSerRecusados() {
        falha(dia(MONDAY, "08:00", null, null, "12:00:30"),
                "Os horários devem ser informados em horas e minutos, sem segundos");
        falha(dia(MONDAY, "08:00", null, null, "12:00:00.5"),
                "Os horários devem ser informados em horas e minutos, sem segundos");
    }

    @Test
    void diaDeTrabalhoExigeEntradaESaida() {
        String mensagem = "Entrada e saída são obrigatórias em dia de trabalho";
        falha(dia(MONDAY, null, null, null, "12:00"), mensagem);
        falha(dia(MONDAY, "08:00", null, null, null), mensagem);
    }

    @Test
    void intervaloDeveTerSaidaERetorno() {
        String mensagem = "Saída e retorno do intervalo devem ser informados juntos";
        falha(dia(MONDAY, "08:00", "12:00", null, "17:00"), mensagem);
        falha(dia(MONDAY, "08:00", null, "13:00", "17:00"), mensagem);
    }

    @Test
    void horariosDevemEstarEmOrdem() {
        String mensagem = "Os horários devem estar em ordem crescente, sem virar o dia";
        falha(dia(MONDAY, "22:00", null, null, "02:00"), mensagem);
        falha(dia(MONDAY, "08:00", "13:00", "12:00", "17:00"), mensagem);
        falha(dia(MONDAY, "08:00", "08:00", "09:00", "12:00"), mensagem);
    }

    @Test
    void jornadaDiariaNaoPodePassarDeOitoHoras() {
        falha(dia(MONDAY, "08:00", "12:00", "13:00", "18:00"), "A jornada diária não pode passar de 8 horas");
    }

    @Test
    void acimaDeSeisHorasExigeIntervaloDeUmaADuasHoras() {
        String mensagem = "Jornada acima de 6 horas exige intervalo entre 1 e 2 horas";
        falha(dia(MONDAY, "08:00", "12:00", "12:30", "16:00"), mensagem);
        falha(dia(MONDAY, "07:00", "11:00", "14:00", "17:00"), mensagem);
        falha(dia(MONDAY, "08:00", null, null, "15:00"), mensagem);
    }

    @Test
    void acimaDeQuatroHorasExigeQuinzeMinutos() {
        falha(dia(MONDAY, "08:00", null, null, "13:00"),
                "Jornada acima de 4 horas exige intervalo de ao menos 15 minutos");
    }
}
