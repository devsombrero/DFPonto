package br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public interface RegistrarContatosColaboradorUseCase {
    RetornoEtapaCadastro preencherContatos(RequisicaoContatos requisicaoContatos);
}
