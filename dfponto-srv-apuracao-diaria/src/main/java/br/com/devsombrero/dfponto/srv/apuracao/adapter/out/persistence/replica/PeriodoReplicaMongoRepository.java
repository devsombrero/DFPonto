package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;

public interface PeriodoReplicaMongoRepository extends MongoRepository<PeriodoReplicaDocument, String> {

    @Query(value = "{ 'vinculoId': ?0, 'tipo': ?1, 'dataInicio': { $lte: ?2 }, "
            + "$or: [ { 'dataFim': null }, { 'dataFim': { $gte: ?2 } } ] }", exists = true)
    boolean existeCobrindo(String vinculoId, TipoPeriodo tipo, LocalDate data);
}
