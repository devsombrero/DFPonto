package br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public interface FinalizarCadastroColaboradorUseCase {
    RetornoEtapaCadastro finalizarCadastro(
            RequisicaoFinalizacaoCadastro requisicao
    );
}