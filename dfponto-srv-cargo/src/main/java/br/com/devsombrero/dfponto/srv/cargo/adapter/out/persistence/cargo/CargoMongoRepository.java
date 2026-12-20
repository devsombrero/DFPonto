package br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo;

import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CargoMongoRepository extends MongoRepository<CargoDocument, String> {
    Page<CargoDocument> findByStatus(StatusCargo status, Pageable pageable);
    boolean existsByNomeNormalizado(String nomeNormalizado);
    boolean existsByNomeNormalizadoAndIdNot(String nomeNormalizado, String id);
}
