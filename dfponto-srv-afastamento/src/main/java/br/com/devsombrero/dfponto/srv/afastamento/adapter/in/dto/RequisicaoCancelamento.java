package br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "RequisicaoCancelamento", description = "Motivo do cancelamento do afastamento")
public record RequisicaoCancelamento(
        @NotBlank(message = "Motivo é obrigatório")
        @Size(max = 500, message = "Motivo deve ter no máximo 500 caracteres")
        String motivo
) {
}
