package br.com.devsombrero.dfponto.srv.empresa.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(name = "RequisicaoEmpresa", description = "Dados do empregador")
public record RequisicaoEmpresa(
        @NotBlank(groups = Cadastro.class, message = "Razão social é obrigatória")
        String razaoSocial,

        String nomeFantasia,

        @NotBlank(groups = Cadastro.class, message = "CNPJ é obrigatório")
        @Pattern(regexp = "\\d{14}", message = "CNPJ deve ter 14 dígitos")
        String cnpj,

        String inscricaoEstadual,

        @NotBlank(groups = Cadastro.class, message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @NotBlank(groups = Cadastro.class, message = "Telefone é obrigatório")
        String telefone,

        @NotNull(groups = Cadastro.class, message = "Endereço é obrigatório")
        @Valid
        RequisicaoEndereco endereco,

        @Schema(description = "Usado apenas na atualização. No cadastro a empresa é sempre criada como ATIVA.")
        StatusEmpresa status
) {
    public Empresa toDomain() {
        return new Empresa(
                razaoSocial,
                nomeFantasia,
                cnpj,
                inscricaoEstadual,
                email,
                telefone,
                endereco == null ? null : endereco.toDomain(),
                status
        );
    }
}
