package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MarcacaoMongoRepository extends MongoRepository<MarcacaoDocument, String> {

    Optional<MarcacaoDocument> findTopByVinculoIdOrderByNsrDesc(String vinculoId);

    boolean existsByVinculoIdAndDataHoraAndStatus(String vinculoId, LocalDateTime dataHora, StatusMarcacao status);

    @Query("{ '_id': ?0, 'status': 'VALIDA' }")
    @Update("{ '$set': { 'status': 'DESCONSIDERADA', 'motivoDesconsideracao': ?1 } }")
    long desconsiderarSeValida(String id, String motivoDesconsideracao);

    @Query("{ 'vinculoId': ?0, 'dataHora': { $gte: ?1, $lt: ?2 } }")
    Page<MarcacaoDocument> buscarPorPeriodo(
            String vinculoId,
            LocalDateTime inicio,
            LocalDateTime fim,
            Pageable pageable
    );
}
