package br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;

import java.util.Optional;

public interface ColaboradorGateway {
    Colaborador salvar(Colaborador colaborador);
    Optional<Colaborador> buscarPorId(String id);
    void removerPorId(String id);
}
