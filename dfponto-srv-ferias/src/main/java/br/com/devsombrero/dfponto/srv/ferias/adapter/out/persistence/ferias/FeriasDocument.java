package br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias;

import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document("ferias")
@CompoundIndex(name = "idx_ferias_vinculo_inicio", def = "{'vinculoId': 1, 'dataInicio': -1}")
public record FeriasDocument(
        @Id
        String id,
        String vinculoId,
        LocalDate periodoAquisitivoInicio,
        LocalDate dataInicio,
        Integer dias,
        Integer diasAbono,
        String observacao,
        StatusFerias status,
        String motivoCancelamento,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static FeriasDocument fromDomain(Ferias ferias) {
        return new FeriasDocument(
                ferias.id(),
                ferias.vinculoId(),
                ferias.periodoAquisitivoInicio(),
                ferias.dataInicio(),
                ferias.dias(),
                ferias.diasAbono(),
                ferias.observacao(),
                ferias.status(),
                ferias.motivoCancelamento(),
                ferias.dataCriacao(),
                ferias.dataAtualizacao()
        );
    }

    public static Ferias toDomain(FeriasDocument document) {
        return new Ferias(
                document.id(),
                document.vinculoId(),
                document.periodoAquisitivoInicio(),
                document.dataInicio(),
                document.dias(),
                document.diasAbono(),
                document.observacao(),
                document.status(),
                document.motivoCancelamento(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public FeriasDocument atualizar(Ferias ferias) {
        return new FeriasDocument(
                this.id,
                this.vinculoId,
                ferias.periodoAquisitivoInicio(),
                ferias.dataInicio(),
                ferias.dias(),
                ferias.diasAbono(),
                ferias.observacao(),
                ferias.status(),
                ferias.motivoCancelamento(),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
