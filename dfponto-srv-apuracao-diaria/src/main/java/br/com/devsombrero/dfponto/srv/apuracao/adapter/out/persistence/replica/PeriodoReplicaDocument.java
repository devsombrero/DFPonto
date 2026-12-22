package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document("periodos")
@CompoundIndex(name = "ix_periodo_vinculo_tipo_inicio", def = "{'vinculoId': 1, 'tipo': 1, 'dataInicio': 1}")
public record PeriodoReplicaDocument(
        @Id String id,
        String vinculoId,
        TipoPeriodo tipo,
        LocalDate dataInicio,
        LocalDate dataFim
) {

    public static PeriodoReplicaDocument fromDomain(PeriodoReplica periodo) {
        return new PeriodoReplicaDocument(periodo.id(), periodo.vinculoId(), periodo.tipo(),
                periodo.dataInicio(), periodo.dataFim());
    }

    public PeriodoReplica toDomain() {
        return new PeriodoReplica(id, vinculoId, tipo, dataInicio, dataFim);
    }
}
