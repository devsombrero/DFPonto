package br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;

import java.util.Optional;

public interface CadastroColaboradorGateway {
    CadastroColaborador salvar(CadastroColaborador cadastro);
    Optional<CadastroColaborador> buscarPorId(String id);
    void removerPorId(String id);
}
