package br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FeriasMongoRepository extends MongoRepository<FeriasDocument, String> {

    List<FeriasDocument> findByVinculoIdOrderByDataInicioDesc(String vinculoId);
}
