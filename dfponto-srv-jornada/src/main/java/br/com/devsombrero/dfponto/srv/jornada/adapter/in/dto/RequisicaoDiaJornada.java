package br.com.devsombrero.dfponto.srv.jornada.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.jornada.domain.model.DiaJornada;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Schema(name = "RequisicaoDiaJornada", description = "Horários de um dia da semana. Em dia de folga, não envie horários.")
public record RequisicaoDiaJornada(
        @NotNull(message = "Dia da semana é obrigatório")
        DayOfWeek diaSemana,

        @NotNull(message = "Informe se o dia é de folga")
        Boolean folga,

        @Schema(type = "string", example = "08:00") LocalTime entrada,
        @Schema(type = "string", example = "12:00") LocalTime saidaIntervalo,
        @Schema(type = "string", example = "13:00") LocalTime retornoIntervalo,
        @Schema(type = "string", example = "17:00") LocalTime saida
) {
    public DiaJornada toDomain() {
        return new DiaJornada(diaSemana, folga, entrada, saidaIntervalo, retornoIntervalo, saida);
    }
}
