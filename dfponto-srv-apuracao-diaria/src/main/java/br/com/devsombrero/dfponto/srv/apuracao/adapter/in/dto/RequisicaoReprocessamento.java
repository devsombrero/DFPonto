package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RequisicaoReprocessamento(
        @NotBlank(message = "Vínculo é obrigatório")
        String vinculoId,
        @NotNull(message = "Data de início é obrigatória")
        LocalDate dataInicio,
        @NotNull(message = "Data de fim é obrigatória")
        LocalDate dataFim
) {
}
