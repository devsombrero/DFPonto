package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document("vinculos")
public record VinculoReplicaDocument(@Id String id, LocalDate dataAdmissao, LocalDate dataDemissao) {

    public static VinculoReplicaDocument fromDomain(VinculoReplica vinculo) {
        return new VinculoReplicaDocument(vinculo.id(), vinculo.dataAdmissao(), vinculo.dataDemissao());
    }

    public VinculoReplica toDomain() {
        return new VinculoReplica(id, dataAdmissao, dataDemissao);
    }
}
