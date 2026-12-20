package br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VinculoMongoRepository extends MongoRepository<VinculoDocument, String> {

    List<VinculoDocument> findByTrabalhadorIdOrderByDataAdmissaoDesc(String trabalhadorId);

    boolean existsByEmpresaIdAndMatricula(String empresaId, String matricula);

    boolean existsByEmpresaIdAndMatriculaAndIdNot(String empresaId, String matricula, String id);

    boolean existsByTrabalhadorIdAndEmpresaIdAndStatus(
            String trabalhadorId, String empresaId, StatusVinculo status);

    boolean existsByTrabalhadorIdAndEmpresaIdAndStatusAndIdNot(
            String trabalhadorId, String empresaId, StatusVinculo status, String id);
}
