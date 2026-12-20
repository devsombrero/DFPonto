package br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(name = "RequisicaoVinculo", description = "Dados do contrato de trabalho (CLT)")
public record RequisicaoVinculo(
        @Schema(description = "Usado apenas no cadastro; ignorado na atualização.")
        @NotBlank(groups = Cadastro.class, message = "Trabalhador é obrigatório")
        String trabalhadorId,
        @Schema(description = "Usado apenas no cadastro; ignorado na atualização.")
        @NotBlank(groups = Cadastro.class, message = "Empresa é obrigatória")
        String empresaId,
        @NotBlank(groups = Cadastro.class, message = "Cargo é obrigatório")
        String cargoId,
        @NotBlank(groups = Cadastro.class, message = "Departamento é obrigatório")
        String departamentoId,
        @NotBlank(groups = Cadastro.class, message = "Matrícula é obrigatória")
        @Size(max = 20, message = "Matrícula deve ter no máximo 20 caracteres")
        String matricula,
        @NotNull(groups = Cadastro.class, message = "Tipo de contrato é obrigatório")
        TipoContrato tipoContrato,
        @NotNull(groups = Cadastro.class, message = "Data de admissão é obrigatória")
        LocalDate dataAdmissao,
        @Schema(description = "Obrigatória para contratos DETERMINADO e EXPERIENCIA.")
        LocalDate dataFimPrevista,
        @NotNull(groups = Cadastro.class, message = "Salário é obrigatório")
        @Positive(message = "Salário deve ser maior que zero")
        BigDecimal salario,
        @Schema(description = "Carga horária semanal em minutos, no máximo 2640 (44 horas).")
        @NotNull(groups = Cadastro.class, message = "Carga horária semanal é obrigatória")
        @Positive(message = "Carga horária semanal deve ser maior que zero")
        @Max(value = 2640, message = "Carga horária semanal não pode passar de 44 horas (2640 minutos)")
        Integer cargaHorariaSemanal,
        @Schema(description = "Usado apenas na atualização (ATIVO ou AFASTADO). No cadastro o vínculo é sempre ATIVO.")
        StatusVinculo status
) {

    public Vinculo toDomain() {
        return new Vinculo(trabalhadorId, empresaId, cargoId, departamentoId, matricula, tipoContrato,
                dataAdmissao, dataFimPrevista, salario, cargaHorariaSemanal, status);
    }
}
