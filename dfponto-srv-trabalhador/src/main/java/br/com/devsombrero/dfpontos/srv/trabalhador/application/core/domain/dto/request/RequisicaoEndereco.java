package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Endereco;

public record RequisicaoEndereco(
        String cadastroId,
        Endereco endereco
) {
}
