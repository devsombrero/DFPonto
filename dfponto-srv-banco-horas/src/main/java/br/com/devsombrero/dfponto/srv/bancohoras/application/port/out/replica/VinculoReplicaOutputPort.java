package br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;

import java.util.Optional;

public interface VinculoReplicaOutputPort {

    Optional<VinculoReplica> buscar(String id);

    void salvar(VinculoReplica vinculo);

    void remover(String id);
}
