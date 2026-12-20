package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Documentos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DocumentosRequest(
        @NotBlank(message = "Cadastro é obrigatório")
        String cadastroId,
        @NotNull(message = "Documentos são obrigatórios")
        Documentos documentos
) {
}
