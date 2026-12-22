package br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface JornadaMongoRepository extends MongoRepository<JornadaDocument, String> {
    Optional<JornadaDocument> findByDescricaoNormalizada(String descricaoNormalizada);
    boolean existsByDescricaoNormalizada(String descricaoNormalizada);
    boolean existsByDescricaoNormalizadaAndIdNot(String descricaoNormalizada, String id);
}
