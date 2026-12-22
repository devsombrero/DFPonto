package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.model.DiaJornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document("jornadas")
public record JornadaReplicaDocument(@Id String id, int toleranciaMinutos, List<DiaJornadaReplica> dias) {

    public static JornadaReplicaDocument fromDomain(JornadaReplica jornada) {
        return new JornadaReplicaDocument(jornada.id(), jornada.toleranciaMinutos(), jornada.dias());
    }

    public JornadaReplica toDomain() {
        return new JornadaReplica(id, toleranciaMinutos, dias);
    }
}
