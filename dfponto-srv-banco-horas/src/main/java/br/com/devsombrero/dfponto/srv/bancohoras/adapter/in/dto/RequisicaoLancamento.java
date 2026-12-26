package br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RequisicaoLancamento(
        @NotBlank(message = "Vínculo é obrigatório")
        String vinculoId,
        @NotNull(message = "Data é obrigatória")
        LocalDate data,
        @NotNull(message = "Tipo é obrigatório")
        TipoLancamento tipo,
        @NotNull(message = "Minutos são obrigatórios")
        Integer minutos,
        @NotBlank(message = "Justificativa é obrigatória")
        String justificativa
) {
}
