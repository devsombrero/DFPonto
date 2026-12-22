package br.com.devsombrero.dfponto.srv.marcacao.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record RequisicaoMarcacao(
        @NotBlank(message = "Vínculo é obrigatório")
        String vinculoId,
        @NotNull(message = "Data e hora são obrigatórias")
        LocalDateTime dataHora,
        @NotNull(message = "Origem é obrigatória")
        OrigemMarcacao origem,
        @Size(max = 500, message = "Justificativa deve ter no máximo 500 caracteres")
        String justificativa
) {

    public Marcacao toDomain() {
        return new Marcacao(vinculoId, dataHora, origem, justificativa);
    }
}
