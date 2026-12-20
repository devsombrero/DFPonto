package br.com.devsombrero.dfponto.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public interface StartCadastroColaboradorUseCase {
    RetornoEtapaCadastro executar();
}
