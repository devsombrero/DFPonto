package br.com.devsombrero.dfponto.srv.jornada.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(name = "RequisicaoJornada", description = "Jornada padrão semanal")
public record RequisicaoJornada(
        @NotBlank(groups = Cadastro.class, message = "Descrição é obrigatória")
        @Size(max = 100, message = "Descrição deve ter no máximo 100 caracteres")
        String descricao,

        @Schema(description = "Tolerância diária de marcação em minutos (CLT, art. 58, § 1º)")
        @NotNull(groups = Cadastro.class, message = "Tolerância é obrigatória")
        @Min(value = 0, message = "Tolerância não pode ser negativa")
        @Max(value = 10, message = "Tolerância não pode passar de 10 minutos")
        Integer toleranciaMinutos,

        @Schema(description = "Os 7 dias da semana. Na atualização, substitui a semana inteira.")
        @NotNull(groups = Cadastro.class, message = "Dias da semana são obrigatórios")
        @Size(min = 7, max = 7, message = "Informe os 7 dias da semana")
        List<@NotNull(message = "Dia da semana não pode ser nulo") @Valid RequisicaoDiaJornada> dias
) {
    public Jornada toDomain() {
        return new Jornada(
                descricao,
                toleranciaMinutos,
                dias == null ? null : dias.stream().map(RequisicaoDiaJornada::toDomain).toList()
        );
    }
}
