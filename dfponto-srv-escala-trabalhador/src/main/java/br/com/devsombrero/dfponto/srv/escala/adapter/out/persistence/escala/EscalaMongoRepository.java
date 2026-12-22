package br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EscalaMongoRepository extends MongoRepository<EscalaDocument, String> {

    List<EscalaDocument> findByVinculoIdOrderByDataInicioDesc(String vinculoId);
}
