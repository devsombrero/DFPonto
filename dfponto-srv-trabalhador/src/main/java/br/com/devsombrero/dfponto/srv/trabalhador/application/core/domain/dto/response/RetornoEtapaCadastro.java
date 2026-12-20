package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;

public record RetornoEtapaCadastro(
        String cadastroId,
        EtapaCadastro etapaCadastro
) {
}
