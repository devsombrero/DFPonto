package br.com.devsombrero.dfponto.srv.jornada.domain.model;

import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture.dia;
import static br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture.semanaCom;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JornadaTest {

    private static void falha(List<DiaJornada> dias, String mensagem) {
        assertThatThrownBy(() -> new Jornada("X", 0, dias).validar())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage(mensagem);
    }

    @Test
    void semanaPadraoDeveSerValidaComQuarentaEQuatroHoras() {
        Jornada jornada = JornadaFixture.jornadaNova();

        assertThatCode(jornada::validar).doesNotThrowAnyException();
        assertThat(jornada.cargaSemanalMinutos()).isEqualTo(Jornada.CARGA_SEMANAL_MAXIMA);
        assertThat(jornada.id()).isNull();
    }

    @Test
    void regrasDaSemanaDevemSerValidadas() {
        falha(semanaCom(DayOfWeek.TUESDAY, JornadaFixture.diaUtil(DayOfWeek.MONDAY)), "Dia da semana repetido: MONDAY");
        falha(JornadaFixture.semana().subList(0, 6), "A jornada deve ter os 7 dias da semana");
        falha(semanaCom(DayOfWeek.SUNDAY, dia(DayOfWeek.SUNDAY, "08:00", null, null, "10:00")),
                "A jornada deve ter ao menos um dia de folga (DSR)");
        falha(semanaCom(DayOfWeek.SATURDAY, JornadaFixture.diaUtil(DayOfWeek.SATURDAY)),
                "A carga semanal não pode passar de 44 horas (2640 minutos)");
        falha(semanaCom(DayOfWeek.MONDAY, dia(DayOfWeek.MONDAY, "08:00", null, null, null)),
                "Entrada e saída são obrigatórias em dia de trabalho: MONDAY");
    }

    @Test
    void mesclarDeveManterValoresAusentes() {
        Jornada atual = JornadaFixture.jornadaSalva();

        assertThat(atual.mesclar(new Jornada(null, null, null))).isEqualTo(atual);
        assertThat(atual.mesclar(new Jornada("  ", null, null))).isEqualTo(atual);

        List<DiaJornada> novaSemana = semanaCom(DayOfWeek.SATURDAY, DiaJornada.deFolga(DayOfWeek.SATURDAY));
        Jornada mesclada = atual.mesclar(new Jornada("Comercial 40h", 5, novaSemana));

        assertThat(mesclada).isEqualTo(new Jornada(JornadaFixture.ID, "Comercial 40h", 5, novaSemana,
                JornadaFixture.DATA, JornadaFixture.DATA));
        assertThat(mesclada.cargaSemanalMinutos()).isEqualTo(2400);
    }
}
