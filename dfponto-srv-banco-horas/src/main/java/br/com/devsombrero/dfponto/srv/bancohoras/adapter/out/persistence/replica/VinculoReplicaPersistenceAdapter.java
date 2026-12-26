package br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VinculoReplicaPersistenceAdapter implements VinculoReplicaOutputPort {

    private final VinculoReplicaMongoRepository repository;

    public VinculoReplicaPersistenceAdapter(final VinculoReplicaMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<VinculoReplica> buscar(String id) {
        return repository.findById(id).map(VinculoReplicaDocument::toDomain);
    }

    @Override
    public void salvar(VinculoReplica vinculo) {
        repository.save(VinculoReplicaDocument.fromDomain(vinculo));
    }

    @Override
    public void remover(String id) {
        repository.deleteById(id);
    }
}
