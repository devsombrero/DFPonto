package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Endereco;

public record EnderecoRequest(
        String cadastroId,
        Endereco endereco
) {
}
