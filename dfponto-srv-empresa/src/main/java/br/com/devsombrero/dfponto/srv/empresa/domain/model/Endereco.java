package br.com.devsombrero.dfponto.srv.empresa.domain.model;

public record Endereco(
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        String cep
) {
}
