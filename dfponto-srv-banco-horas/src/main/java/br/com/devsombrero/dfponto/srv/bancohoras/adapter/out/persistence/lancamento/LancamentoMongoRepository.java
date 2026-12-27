package br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.lancamento;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface LancamentoMongoRepository extends MongoRepository<LancamentoDocument, String> {

    @Aggregation(pipeline = {
            "{ $match: { vinculoId: ?0 } }",
            "{ $group: { _id: null, total: { $sum: '$minutos' } } }"
    })
    Long somarSaldo(String vinculoId);

    @Aggregation(pipeline = {
            "{ $match: { vinculoId: ?0, data: { $lt: ?1 } } }",
            "{ $group: { _id: null, total: { $sum: '$minutos' } } }"
    })
    Long somarSaldoAntesDe(String vinculoId, LocalDate data);

    @Query(value = "{ 'vinculoId': ?0, 'data': { $gte: ?1, $lte: ?2 } }", sort = "{ 'data': 1, 'dataRegistro': 1 }")
    List<LancamentoDocument> buscarPorPeriodo(String vinculoId, LocalDate dataInicio, LocalDate dataFim);
}
