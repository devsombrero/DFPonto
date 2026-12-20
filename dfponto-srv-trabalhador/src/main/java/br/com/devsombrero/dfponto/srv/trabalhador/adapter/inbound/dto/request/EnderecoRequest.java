package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Endereco;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnderecoRequest(
        @NotBlank(message = "Cadastro é obrigatório")
        String cadastroId,
        @NotNull(message = "Endereço é obrigatório")
        Endereco endereco
) {
}
