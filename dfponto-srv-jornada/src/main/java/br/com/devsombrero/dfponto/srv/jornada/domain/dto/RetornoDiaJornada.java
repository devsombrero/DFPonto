package br.com.devsombrero.dfponto.srv.jornada.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record RetornoDiaJornada(
        DayOfWeek diaSemana,
        boolean folga,
        @JsonFormat(pattern = "HH:mm") LocalTime entrada,
        @JsonFormat(pattern = "HH:mm") LocalTime saidaIntervalo,
        @JsonFormat(pattern = "HH:mm") LocalTime retornoIntervalo,
        @JsonFormat(pattern = "HH:mm") LocalTime saida,
        int cargaDiariaMinutos
) {
}
