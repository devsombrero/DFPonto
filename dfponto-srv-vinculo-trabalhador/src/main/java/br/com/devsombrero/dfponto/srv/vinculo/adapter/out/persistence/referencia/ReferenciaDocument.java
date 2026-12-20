package br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.referencia;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Referencia;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("referencias")
public record ReferenciaDocument(
        @Id
        String chave,
        TipoReferencia tipo,
        String referenciaId,
        String nome,
        boolean ativa
) {

    public static String chave(TipoReferencia tipo, String id) {
        return tipo.name() + ":" + id;
    }

    public static ReferenciaDocument fromDomain(Referencia referencia) {
        return new ReferenciaDocument(
                chave(referencia.tipo(), referencia.id()),
                referencia.tipo(),
                referencia.id(),
                referencia.nome(),
                referencia.ativa()
        );
    }

    public Referencia toDomain() {
        return new Referencia(tipo, referenciaId, nome, ativa);
    }
}
