package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("marcacoes")
@CompoundIndex(name = "ix_marcacao_vinculo_data_hora", def = "{'vinculoId': 1, 'dataHora': 1}")
public record MarcacaoReplicaDocument(@Id String id, String vinculoId, LocalDateTime dataHora) {

    public static MarcacaoReplicaDocument fromDomain(MarcacaoReplica marcacao) {
        return new MarcacaoReplicaDocument(marcacao.id(), marcacao.vinculoId(), marcacao.dataHora());
    }
}
