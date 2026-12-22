package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface MarcacaoReplicaMongoRepository extends MongoRepository<MarcacaoReplicaDocument, String> {

    @Query(value = "{ 'vinculoId': ?0, 'dataHora': { $gte: ?1, $lt: ?2 } }", sort = "{ 'dataHora': 1 }")
    List<MarcacaoReplicaDocument> buscarNoIntervalo(
            String vinculoId, LocalDateTime inicio, LocalDateTime fim);
}
