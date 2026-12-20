package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Contatos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ContatosRequest(
        @NotBlank(message = "Cadastro é obrigatório")
        String cadastroId,
        @NotNull(message = "Contatos são obrigatórios")
        Contatos contatos
) {
}
