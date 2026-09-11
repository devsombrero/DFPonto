package br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public interface RegistrarEnderecoColaboradorUseCase {
    RetornoEtapaCadastro preencherEndereco(RequisicaoEndereco endereco);
}
