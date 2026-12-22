package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface VinculoReplicaMongoRepository extends MongoRepository<VinculoReplicaDocument, String> {
}
