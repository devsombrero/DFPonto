package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.Optional;

public interface ApuracaoMongoRepository extends MongoRepository<ApuracaoDocument, String> {

    Optional<ApuracaoDocument> findByVinculoIdAndData(String vinculoId, LocalDate data);

    @Query("{ 'vinculoId': ?0, 'data': { $gte: ?1, $lte: ?2 } }")
    Page<ApuracaoDocument> buscarPorPeriodo(String vinculoId, LocalDate dataInicio, LocalDate dataFim, Pageable pageable);
}
