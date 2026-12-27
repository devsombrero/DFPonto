package br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("vinculos")
public record VinculoReplicaDocument(@Id String id, boolean ativo) {

    public static VinculoReplicaDocument fromDomain(VinculoReplica vinculo) {
        return new VinculoReplicaDocument(vinculo.id(), vinculo.ativo());
    }

    public VinculoReplica toDomain() {
        return new VinculoReplica(id, ativo);
    }
}
