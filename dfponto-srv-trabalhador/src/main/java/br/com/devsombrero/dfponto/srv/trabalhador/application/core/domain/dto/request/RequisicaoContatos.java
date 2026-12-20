package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Contatos;

public record RequisicaoContatos(
        String cadastroId,
        Contatos contatos
) {
}
