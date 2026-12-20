package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request;

import jakarta.validation.constraints.NotBlank;

public record FinalizacaoCadastroRequest(
        @NotBlank(message = "Cadastro é obrigatório")
        String cadastroId,
        String urlFoto
) {
}