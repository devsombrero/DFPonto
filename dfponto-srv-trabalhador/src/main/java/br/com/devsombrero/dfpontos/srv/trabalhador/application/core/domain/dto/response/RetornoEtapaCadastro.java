package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;

public record RetornoEtapaCadastro(
        String cadastroId,
        EtapaCadastro etapaCadastro
) {
}
