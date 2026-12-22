package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public record DiaJornadaReplica(
        DayOfWeek diaSemana,
        boolean folga,
        LocalTime entrada,
        LocalTime saidaIntervalo,
        LocalTime retornoIntervalo,
        LocalTime saida
) {

    public List<LocalTime> horarios() {
        return Stream.of(entrada, saidaIntervalo, retornoIntervalo, saida).filter(Objects::nonNull).toList();
    }
}
