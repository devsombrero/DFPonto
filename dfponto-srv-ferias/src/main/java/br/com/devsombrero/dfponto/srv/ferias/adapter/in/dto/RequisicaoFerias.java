package br.com.devsombrero.dfponto.srv.ferias.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(name = "RequisicaoFerias", description = "Programação de férias de um vínculo")
public record RequisicaoFerias(
        @Schema(description = "Usado apenas na programação; na alteração, se enviado, deve ser o mesmo vínculo.")
        @NotBlank(groups = Cadastro.class, message = "Vínculo é obrigatório")
        String vinculoId,

        @Schema(description = "Início do período aquisitivo (12 meses) a que as férias se referem", example = "2025-01-02")
        @NotNull(groups = Cadastro.class, message = "Início do período aquisitivo é obrigatório")
        LocalDate periodoAquisitivoInicio,

        @NotNull(groups = Cadastro.class, message = "Data de início é obrigatória")
        LocalDate dataInicio,

        @Schema(description = "Dias de descanso, de 5 a 30", example = "20")
        @NotNull(groups = Cadastro.class, message = "Dias é obrigatório")
        @Min(value = Ferias.DIAS_MINIMOS, message = "Férias devem ter pelo menos 5 dias")
        @Max(value = Ferias.DIAS_DIREITO, message = "Férias devem ter no máximo 30 dias")
        Integer dias,

        @Schema(description = "Dias vendidos como abono pecuniário, de 0 a 10. Padrão 0.", example = "10")
        @Min(value = 0, message = "Abono não pode ser negativo")
        @Max(value = Ferias.ABONO_MAXIMO, message = "Abono deve ter no máximo 10 dias")
        Integer diasAbono,

        @Size(max = 500, message = "Observação deve ter no máximo 500 caracteres")
        String observacao
) {

    public Ferias toDomain() {
        return new Ferias(vinculoId, periodoAquisitivoInicio, dataInicio, dias, diasAbono, observacao);
    }
}
