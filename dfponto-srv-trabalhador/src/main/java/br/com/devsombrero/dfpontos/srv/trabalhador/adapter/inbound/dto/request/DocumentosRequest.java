package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Documentos;

public record DocumentosRequest(
        String cadastroId,
        Documentos documentos
) {
}
