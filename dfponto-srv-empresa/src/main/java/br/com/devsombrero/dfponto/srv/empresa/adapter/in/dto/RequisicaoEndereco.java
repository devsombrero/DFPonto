package br.com.devsombrero.dfponto.srv.empresa.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.empresa.domain.model.Endereco;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "RequisicaoEndereco", description = "Endereço da empresa")
public record RequisicaoEndereco(
        @NotBlank(groups = Cadastro.class, message = "Logradouro é obrigatório")
        String logradouro,

        @NotBlank(groups = Cadastro.class, message = "Número é obrigatório")
        String numero,

        String complemento,

        @NotBlank(groups = Cadastro.class, message = "Bairro é obrigatório")
        String bairro,

        @NotBlank(groups = Cadastro.class, message = "Cidade é obrigatória")
        String cidade,

        @NotBlank(groups = Cadastro.class, message = "UF é obrigatória")
        @Pattern(regexp = "[A-Z]{2}", message = "UF deve ter duas letras maiúsculas")
        String uf,

        @NotBlank(groups = Cadastro.class, message = "CEP é obrigatório")
        @Pattern(regexp = "\\d{8}", message = "CEP deve ter 8 dígitos")
        String cep
) {
    public Endereco toDomain() {
        return new Endereco(logradouro, numero, complemento, bairro, cidade, uf, cep);
    }
}
