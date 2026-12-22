package br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala;

import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document("escalas")
@CompoundIndex(name = EscalaDocument.INDICE_VINCULO_INICIO, def = "{'vinculoId': 1, 'dataInicio': 1}", unique = true)
public record EscalaDocument(
        @Id
        String id,
        String vinculoId,
        String jornadaId,
        LocalDate dataInicio,
        LocalDate dataFim,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static final String INDICE_VINCULO_INICIO = "uk_escala_vinculo_inicio";

    public static EscalaDocument fromDomain(Escala escala) {
        return new EscalaDocument(
                escala.id(),
                escala.vinculoId(),
                escala.jornadaId(),
                escala.dataInicio(),
                escala.dataFim(),
                escala.dataCriacao(),
                escala.dataAtualizacao()
        );
    }

    public static Escala toDomain(EscalaDocument document) {
        return new Escala(
                document.id(),
                document.vinculoId(),
                document.jornadaId(),
                document.dataInicio(),
                document.dataFim(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public EscalaDocument atualizar(Escala escala) {
        return new EscalaDocument(
                this.id,
                this.vinculoId,
                escala.jornadaId(),
                escala.dataInicio(),
                escala.dataFim(),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
