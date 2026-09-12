package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.repository;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity.CadastroColaboradorEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CadastroColaboradorRepository
        extends MongoRepository<CadastroColaboradorEntity, String> {
}
