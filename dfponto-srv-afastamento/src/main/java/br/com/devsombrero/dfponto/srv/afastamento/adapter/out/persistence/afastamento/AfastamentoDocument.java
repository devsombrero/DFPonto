package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document("afastamentos")
@CompoundIndex(name = "idx_afastamento_vinculo_inicio", def = "{'vinculoId': 1, 'dataInicio': -1}")
public record AfastamentoDocument(
        @Id
        String id,
        String vinculoId,
        TipoAfastamento tipo,
        LocalDate dataInicio,
        LocalDate dataFim,
        String cid,
        String observacao,
        StatusAfastamento status,
        String motivoCancelamento,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static AfastamentoDocument fromDomain(Afastamento afastamento) {
        return new AfastamentoDocument(
                afastamento.id(),
                afastamento.vinculoId(),
                afastamento.tipo(),
                afastamento.dataInicio(),
                afastamento.dataFim(),
                afastamento.cid(),
                afastamento.observacao(),
                afastamento.status(),
                afastamento.motivoCancelamento(),
                afastamento.dataCriacao(),
                afastamento.dataAtualizacao()
        );
    }

    public static Afastamento toDomain(AfastamentoDocument document) {
        return new Afastamento(
                document.id(),
                document.vinculoId(),
                document.tipo(),
                document.dataInicio(),
                document.dataFim(),
                document.cid(),
                document.observacao(),
                document.status(),
                document.motivoCancelamento(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public AfastamentoDocument atualizar(Afastamento afastamento) {
        return new AfastamentoDocument(
                this.id,
                this.vinculoId,
                afastamento.tipo(),
                afastamento.dataInicio(),
                afastamento.dataFim(),
                afastamento.cid(),
                afastamento.observacao(),
                afastamento.status(),
                afastamento.motivoCancelamento(),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
