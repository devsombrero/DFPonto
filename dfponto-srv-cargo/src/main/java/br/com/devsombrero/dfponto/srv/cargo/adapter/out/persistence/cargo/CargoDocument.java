package br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo;

import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Locale;

import static br.com.devsombrero.dfponto.srv.cargo.utils.PersistenceUtils.valorOuAtual;

@Document("cargos")
public record CargoDocument(
        @Id
        String id,
        String nome,
        @Indexed(unique = true)
        String nomeNormalizado,
        String cbo,
        String descricao,
        String nivel,
        StatusCargo status,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static String normalizar(String nome) {
        return nome == null ? null : nome.trim().toLowerCase(Locale.ROOT);
    }

    public static CargoDocument fromDomain(Cargo cargo) {
        return new CargoDocument(
                cargo.id(),
                cargo.nome(),
                normalizar(cargo.nome()),
                cargo.cbo(),
                cargo.descricao(),
                cargo.nivel(),
                cargo.status(),
                cargo.dataCriacao(),
                cargo.dataAtualizacao()
        );
    }

    public static Cargo toDomain(CargoDocument document) {
        return new Cargo(
                document.id(),
                document.nome(),
                document.cbo(),
                document.descricao(),
                document.nivel(),
                document.status(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public CargoDocument atualizar(Cargo cargo) {
        String novoNome = valorOuAtual(this.nome, cargo.nome());

        return new CargoDocument(
                this.id,
                novoNome,
                normalizar(novoNome),
                valorOuAtual(this.cbo, cargo.cbo()),
                valorOuAtual(this.descricao, cargo.descricao()),
                valorOuAtual(this.nivel, cargo.nivel()),
                valorOuAtual(this.status, cargo.status()),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
