package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Documentos;

public record RequisicaoDocumentos(
        String cadastroId,
        Documentos documentos
) {
}
