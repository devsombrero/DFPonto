package br.com.devsombrero.dfponto.srv.marcacao.adapter.in.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequisicaoDesconsideracao(
        @NotBlank(message = "Justificativa é obrigatória")
        @Size(max = 500, message = "Justificativa deve ter no máximo 500 caracteres")
        String justificativa
) {
}
