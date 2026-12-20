package br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento;

import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

import static br.com.devsombrero.dfponto.srv.departamento.utils.PersistenceUtils.valorOuAtual;

@Document("departamentos")
public record DepartamentoDocument(
        @Id
        String id,
        String nome,
        @Indexed(unique = true)
        String codigo,
        String descricao,
        String centroCusto,
        StatusDepartamento status,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static DepartamentoDocument fromDomain(Departamento departamento) {
        return new DepartamentoDocument(
                departamento.id(),
                departamento.nome(),
                departamento.codigo(),
                departamento.descricao(),
                departamento.centroCusto(),
                departamento.status(),
                departamento.dataCriacao(),
                departamento.dataAtualizacao()
        );
    }

    public static Departamento toDomain(DepartamentoDocument document) {
        return new Departamento(
                document.id(),
                document.nome(),
                document.codigo(),
                document.descricao(),
                document.centroCusto(),
                document.status(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public DepartamentoDocument atualizar(Departamento departamento) {
        return new DepartamentoDocument(
                this.id,
                valorOuAtual(this.nome, departamento.nome()),
                valorOuAtual(this.codigo, departamento.codigo()),
                valorOuAtual(this.descricao, departamento.descricao()),
                valorOuAtual(this.centroCusto, departamento.centroCusto()),
                valorOuAtual(this.status, departamento.status()),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
