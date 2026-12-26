package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.referencia;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReferenciaMongoRepository extends MongoRepository<ReferenciaDocument, String> {
}
