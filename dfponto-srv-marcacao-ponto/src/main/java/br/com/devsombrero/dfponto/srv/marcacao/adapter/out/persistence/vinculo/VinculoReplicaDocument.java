package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.vinculo;

import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document("vinculos")
public record VinculoReplicaDocument(
        @Id
        String id,
        String matricula,
        LocalDate dataAdmissao,
        boolean ativo
) {

    public static VinculoReplicaDocument fromDomain(VinculoReplica vinculo) {
        return new VinculoReplicaDocument(vinculo.id(), vinculo.matricula(), vinculo.dataAdmissao(), vinculo.ativo());
    }

    public VinculoReplica toDomain() {
        return new VinculoReplica(id, matricula, dataAdmissao, ativo);
    }
}
