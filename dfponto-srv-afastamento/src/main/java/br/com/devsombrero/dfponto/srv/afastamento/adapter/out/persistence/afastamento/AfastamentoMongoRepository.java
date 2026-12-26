package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AfastamentoMongoRepository extends MongoRepository<AfastamentoDocument, String> {

    List<AfastamentoDocument> findByVinculoIdOrderByDataInicioDesc(String vinculoId);
}
