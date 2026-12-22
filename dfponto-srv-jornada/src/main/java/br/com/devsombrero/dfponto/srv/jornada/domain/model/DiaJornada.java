package br.com.devsombrero.dfponto.srv.jornada.domain.model;

import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public record DiaJornada(
        DayOfWeek diaSemana,
        boolean folga,
        LocalTime entrada,
        LocalTime saidaIntervalo,
        LocalTime retornoIntervalo,
        LocalTime saida
) {

    public static final int CARGA_DIARIA_MAXIMA = 480;
    private static final int SEIS_HORAS = 360;
    private static final int QUATRO_HORAS = 240;

    public static DiaJornada deFolga(DayOfWeek diaSemana) {
        return new DiaJornada(diaSemana, true, null, null, null, null);
    }

    public int minutosIntervalo() {
        return saidaIntervalo == null ? 0 : minutos(saidaIntervalo, retornoIntervalo);
    }

    public int cargaMinutos() {
        return folga ? 0 : minutos(entrada, saida) - minutosIntervalo();
    }

    public void validar() {
        if (folga) {
            if (horarios().findAny().isPresent()) {
                throw erro("Dia de folga não pode ter horários");
            }
            return;
        }
        if (entrada == null || saida == null) {
            throw erro("Entrada e saída são obrigatórias em dia de trabalho");
        }
        if (horarios().anyMatch(horario -> horario.getSecond() != 0 || horario.getNano() != 0)) {
            throw erro("Os horários devem ser informados em horas e minutos, sem segundos");
        }
        if ((saidaIntervalo == null) != (retornoIntervalo == null)) {
            throw erro("Saída e retorno do intervalo devem ser informados juntos");
        }
        List<LocalTime> horarios = horarios().toList();
        for (int i = 1; i < horarios.size(); i++) {
            if (!horarios.get(i - 1).isBefore(horarios.get(i))) {
                throw erro("Os horários devem estar em ordem crescente, sem virar o dia");
            }
        }
        int carga = cargaMinutos();
        int intervalo = minutosIntervalo();
        if (carga > CARGA_DIARIA_MAXIMA) {
            throw erro("A jornada diária não pode passar de 8 horas");
        }
        if (carga > SEIS_HORAS && (intervalo < 60 || intervalo > 120)) {
            throw erro("Jornada acima de 6 horas exige intervalo entre 1 e 2 horas");
        }
        if (carga > QUATRO_HORAS && carga <= SEIS_HORAS && intervalo < 15) {
            throw erro("Jornada acima de 4 horas exige intervalo de ao menos 15 minutos");
        }
    }

    private Stream<LocalTime> horarios() {
        return Stream.of(entrada, saidaIntervalo, retornoIntervalo, saida).filter(Objects::nonNull);
    }

    private EntidadeUnprocessableException erro(String mensagem) {
        return new EntidadeUnprocessableException(mensagem + ": " + diaSemana);
    }

    private static int minutos(LocalTime inicio, LocalTime fim) {
        return (int) Duration.between(inicio, fim).toMinutes();
    }
}
