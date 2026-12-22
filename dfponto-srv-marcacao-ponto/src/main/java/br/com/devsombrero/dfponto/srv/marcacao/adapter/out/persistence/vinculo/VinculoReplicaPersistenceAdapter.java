package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.vinculo;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VinculoReplicaPersistenceAdapter implements VinculoReplicaOutputPort {

    private final VinculoReplicaMongoRepository repository;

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
