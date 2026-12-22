package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReplicasTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 5);
    private static final LocalDate FIM = LocalDate.of(2026, 1, 31);

    @Test
    void vinculoDeveEstarContratadoEntreAdmissaoEDemissao() {
        VinculoReplica desligado = new VinculoReplica("v", INICIO, FIM);

        assertThat(desligado.contratadoEm(INICIO)).isTrue();
        assertThat(desligado.contratadoEm(FIM)).isTrue();
        assertThat(desligado.contratadoEm(INICIO.minusDays(1))).isFalse();
        assertThat(desligado.contratadoEm(FIM.plusDays(1))).isFalse();
        assertThat(new VinculoReplica("v", null, null).contratadoEm(INICIO)).isTrue();
    }

    @Test
    void escalaDeveEstarVigenteNoPeriodo() {
        EscalaReplica encerrada = new EscalaReplica("e", "v", "j", INICIO, FIM);

        assertThat(encerrada.vigenteEm(INICIO)).isTrue();
        assertThat(encerrada.vigenteEm(INICIO.minusDays(1))).isFalse();
        assertThat(encerrada.vigenteEm(FIM.plusDays(1))).isFalse();
        assertThat(ApuracaoFixture.escala().vigenteEm(LocalDate.of(2030, 1, 1))).isTrue();
    }

    @Test
    void jornadaDeveEncontrarODiaDaSemana() {
        JornadaReplica jornada = new JornadaReplica("j", 5, List.of(ApuracaoFixture.diaComercial(DayOfWeek.MONDAY)));

        assertThat(jornada.dia(DayOfWeek.MONDAY)).isPresent();
        assertThat(jornada.dia(DayOfWeek.TUESDAY)).isEmpty();
    }

    @Test
    void horariosDevemIgnorarIntervaloAusente() {
        DiaJornadaReplica semIntervalo = new DiaJornadaReplica(DayOfWeek.SATURDAY, false,
                LocalTime.of(8, 0), null, null, LocalTime.of(12, 0));

        assertThat(semIntervalo.horarios()).containsExactly(LocalTime.of(8, 0), LocalTime.of(12, 0));
        assertThat(ApuracaoFixture.diaFolga(DayOfWeek.SUNDAY).horarios()).isEmpty();
    }

    @Test
    void recordsDeReplicaDevemExporCampos() {
        MarcacaoReplica marcacao = new MarcacaoReplica("m", "v", LocalDateTime.of(2026, 1, 12, 8, 0));
        PeriodoReplica periodo = new PeriodoReplica("p", "v", TipoPeriodo.FERIAS, INICIO, FIM);

        assertThat(marcacao.dataHora().toLocalDate()).isEqualTo(LocalDate.of(2026, 1, 12));
        assertThat(periodo.tipo()).isEqualTo(TipoPeriodo.FERIAS);
        assertThat(ApuracaoDiaria.idPara("v", INICIO)).isEqualTo("v_2026-01-05");
    }
}
