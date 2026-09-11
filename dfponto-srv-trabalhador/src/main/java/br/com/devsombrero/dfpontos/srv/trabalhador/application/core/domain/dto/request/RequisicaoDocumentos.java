package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Documentos;

public record RequisicaoDocumentos(
        String cadastroId,
        Documentos documentos
) {
}
