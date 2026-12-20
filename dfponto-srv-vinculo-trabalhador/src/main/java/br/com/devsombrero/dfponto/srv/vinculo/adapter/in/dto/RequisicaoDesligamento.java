package br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(name = "RequisicaoDesligamento", description = "Dados do desligamento do vínculo")
public record RequisicaoDesligamento(
        @NotNull(message = "Data de demissão é obrigatória")
        LocalDate dataDemissao,
        @NotBlank(message = "Motivo do desligamento é obrigatório")
        String motivoDesligamento
) {
}
