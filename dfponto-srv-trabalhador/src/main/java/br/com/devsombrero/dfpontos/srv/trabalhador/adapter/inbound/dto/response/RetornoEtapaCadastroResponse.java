package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;

public record RetornoEtapaCadastroResponse(
        String cadastroId,
        EtapaCadastro etapaCadastro
) {
}