package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Rg;

public record RequisicaoFiltroColaborador(
        String tenantId,
        String colaboradorId,
        String nome,
        Cpf cpf,
        Rg rg,
        Integer pagina,
        Integer tamanho
) {
}