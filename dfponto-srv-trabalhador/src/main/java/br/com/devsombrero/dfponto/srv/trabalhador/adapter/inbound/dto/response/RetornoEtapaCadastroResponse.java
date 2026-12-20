package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.response;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;

public record RetornoEtapaCadastroResponse(
        String cadastroId,
        EtapaCadastro etapaCadastro
) {
}