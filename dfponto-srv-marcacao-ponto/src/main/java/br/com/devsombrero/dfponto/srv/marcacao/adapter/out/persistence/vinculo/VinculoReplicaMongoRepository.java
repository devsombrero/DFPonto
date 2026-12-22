package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.vinculo;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface VinculoReplicaMongoRepository extends MongoRepository<VinculoReplicaDocument, String> {
}
