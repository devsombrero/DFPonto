package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColaboradorRepository
        extends MongoRepository<ColaboradorEntity, String> {
}