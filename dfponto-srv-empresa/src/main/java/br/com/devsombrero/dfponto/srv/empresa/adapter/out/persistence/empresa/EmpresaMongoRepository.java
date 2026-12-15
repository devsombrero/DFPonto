package br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EmpresaMongoRepository extends MongoRepository<EmpresaDocument, String> {
    Optional<EmpresaDocument> findByCnpj(String cnpj);
    boolean existsByCnpj(String cnpj);
    boolean existsByCnpjAndIdNot(String cnpj, String id);
}
