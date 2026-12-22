package br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo;

import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;

import java.util.Optional;

public interface VinculoReplicaOutputPort {

    Optional<VinculoReplica> buscar(String id);

    void salvar(VinculoReplica vinculo);

    void remover(String id);
}
