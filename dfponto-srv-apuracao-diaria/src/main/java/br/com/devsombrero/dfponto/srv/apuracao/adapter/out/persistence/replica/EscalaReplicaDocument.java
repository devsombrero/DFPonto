package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document("escalas")
@CompoundIndex(name = "ix_escala_vinculo_inicio", def = "{'vinculoId': 1, 'dataInicio': -1}")
public record EscalaReplicaDocument(
        @Id String id,
        String vinculoId,
        String jornadaId,
        LocalDate dataInicio,
        LocalDate dataFim
) {

    public static EscalaReplicaDocument fromDomain(EscalaReplica escala) {
        return new EscalaReplicaDocument(escala.id(), escala.vinculoId(), escala.jornadaId(),
                escala.dataInicio(), escala.dataFim());
    }

    public EscalaReplica toDomain() {
        return new EscalaReplica(id, vinculoId, jornadaId, dataInicio, dataFim);
    }
}
