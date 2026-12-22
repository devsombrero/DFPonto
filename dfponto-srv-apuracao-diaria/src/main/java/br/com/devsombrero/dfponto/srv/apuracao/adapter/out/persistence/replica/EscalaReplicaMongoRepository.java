package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface EscalaReplicaMongoRepository extends MongoRepository<EscalaReplicaDocument, String> {

    Optional<EscalaReplicaDocument> findFirstByVinculoIdAndDataInicioLessThanEqualOrderByDataInicioDesc(
            String vinculoId, LocalDate data);
}
