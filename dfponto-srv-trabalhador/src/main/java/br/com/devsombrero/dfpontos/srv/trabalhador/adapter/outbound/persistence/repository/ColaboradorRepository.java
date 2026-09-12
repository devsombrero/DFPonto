package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.repository;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ColaboradorRepository
        extends MongoRepository<ColaboradorEntity, String> {

    Optional<ColaboradorEntity> findByTenantIdAndCpfNumero(
            String tenantId,
            String numero
    );

    Optional<ColaboradorEntity> findByTenantIdAndMatricula(
            String tenantId,
            String matricula
    );
}