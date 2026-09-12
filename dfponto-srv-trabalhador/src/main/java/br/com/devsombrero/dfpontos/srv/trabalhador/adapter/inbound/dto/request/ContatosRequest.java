package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Contatos;

public record ContatosRequest(
        String cadastroId,
        Contatos contatos
) {
}
