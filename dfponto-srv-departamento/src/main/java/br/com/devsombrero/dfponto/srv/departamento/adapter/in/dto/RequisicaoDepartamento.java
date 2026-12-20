package br.com.devsombrero.dfponto.srv.departamento.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "RequisicaoDepartamento", description = "Dados do departamento")
public record RequisicaoDepartamento(
        @NotBlank(groups = Cadastro.class, message = "Nome é obrigatório")
        String nome,

        @Schema(description = "Código do departamento, até 10 letras maiúsculas ou dígitos", example = "TI01")
        @NotBlank(groups = Cadastro.class, message = "Código é obrigatório")
        @Pattern(regexp = "[A-Z0-9]{1,10}", message = "Código deve ter até 10 letras maiúsculas ou dígitos")
        String codigo,

        String descricao,

        @Schema(description = "Centro de custo do departamento (opcional)")
        String centroCusto,

        @Schema(description = "Usado apenas na atualização. No cadastro o departamento é sempre criado como ATIVO.")
        StatusDepartamento status
) {
    public Departamento toDomain() {
        return new Departamento(nome, codigo, descricao, centroCusto, status);
    }
}
