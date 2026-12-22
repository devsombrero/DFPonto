package br.com.devsombrero.dfponto.srv.escala.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(name = "RequisicaoEscala", description = "Jornada que um vínculo segue a partir de uma data")
public record RequisicaoEscala(
        @Schema(description = "Usado apenas no cadastro; na atualização, se enviado, deve ser o mesmo vínculo.")
        @NotBlank(groups = Cadastro.class, message = "Vínculo é obrigatório")
        String vinculoId,
        @NotBlank(groups = Cadastro.class, message = "Jornada é obrigatória")
        String jornadaId,
        @NotNull(groups = Cadastro.class, message = "Data de início é obrigatória")
        LocalDate dataInicio,
        @Schema(description = "Opcional. Sem data de fim, a escala vale por tempo indeterminado.")
        LocalDate dataFim
) {

    public Escala toDomain() {
        return new Escala(vinculoId, jornadaId, dataInicio, dataFim);
    }
}
