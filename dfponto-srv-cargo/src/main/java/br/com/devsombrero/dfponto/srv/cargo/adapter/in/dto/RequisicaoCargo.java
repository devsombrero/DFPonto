package br.com.devsombrero.dfponto.srv.cargo.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "RequisicaoCargo", description = "Dados do cargo")
public record RequisicaoCargo(
        @NotBlank(groups = Cadastro.class, message = "Nome é obrigatório")
        String nome,

        @Schema(description = "Código CBO (Classificação Brasileira de Ocupações), 6 dígitos", example = "212405")
        @NotBlank(groups = Cadastro.class, message = "CBO é obrigatório")
        @Pattern(regexp = "\\d{6}", message = "CBO deve ter 6 dígitos")
        String cbo,

        String descricao,

        @Schema(description = "Nível do cargo, por exemplo Júnior, Pleno ou Sênior")
        String nivel,

        @Schema(description = "Usado apenas na atualização. No cadastro o cargo é sempre criado como ATIVO.")
        StatusCargo status
) {
    public Cargo toDomain() {
        return new Cargo(nome, cbo, descricao, nivel, status);
    }
}
