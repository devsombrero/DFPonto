package br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada;

import br.com.devsombrero.dfponto.srv.jornada.domain.model.DiaJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Document("jornadas")
public record JornadaDocument(
        @Id
        String id,
        String descricao,
        @Indexed(unique = true, name = "uk_jornada_descricao")
        String descricaoNormalizada,
        Integer toleranciaMinutos,
        List<DiaJornada> dias,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static String normalizar(String descricao) {
        return descricao.trim().toLowerCase(Locale.ROOT);
    }

    public static JornadaDocument fromDomain(Jornada jornada) {
        return new JornadaDocument(
                jornada.id(),
                jornada.descricao(),
                normalizar(jornada.descricao()),
                jornada.toleranciaMinutos(),
                jornada.dias(),
                jornada.dataCriacao(),
                jornada.dataAtualizacao()
        );
    }

    public static Jornada toDomain(JornadaDocument document) {
        return new Jornada(
                document.id(),
                document.descricao(),
                document.toleranciaMinutos(),
                document.dias(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public JornadaDocument atualizar(Jornada jornada) {
        return new JornadaDocument(
                this.id,
                jornada.descricao(),
                normalizar(jornada.descricao()),
                jornada.toleranciaMinutos(),
                jornada.dias(),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
