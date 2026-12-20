package br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento;

import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DepartamentoMongoRepository extends MongoRepository<DepartamentoDocument, String> {
    Page<DepartamentoDocument> findByStatus(StatusDepartamento status, Pageable pageable);
    Optional<DepartamentoDocument> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, String id);
}
