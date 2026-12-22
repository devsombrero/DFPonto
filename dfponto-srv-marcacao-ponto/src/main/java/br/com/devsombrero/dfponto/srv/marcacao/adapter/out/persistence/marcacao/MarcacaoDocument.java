package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("marcacoes")
@CompoundIndex(name = MarcacaoDocument.INDICE_NSR, def = "{'vinculoId': 1, 'nsr': 1}", unique = true)
@CompoundIndex(
        name = MarcacaoDocument.INDICE_MINUTO_VALIDO,
        def = "{'vinculoId': 1, 'dataHora': 1}",
        unique = true,
        partialFilter = "{'status': 'VALIDA'}"
)
public record MarcacaoDocument(
        @Id
        String id,
        String vinculoId,
        LocalDateTime dataHora,
        OrigemMarcacao origem,
        Long nsr,
        StatusMarcacao status,
        String justificativa,
        String motivoDesconsideracao,
        @CreatedDate
        LocalDateTime dataRegistro
) {

    public static final String INDICE_NSR = "uk_marcacao_vinculo_nsr";
    public static final String INDICE_MINUTO_VALIDO = "uk_marcacao_vinculo_minuto_valida";

    public static MarcacaoDocument fromDomain(Marcacao marcacao) {
        return new MarcacaoDocument(
                marcacao.id(),
                marcacao.vinculoId(),
                marcacao.dataHora(),
                marcacao.origem(),
                marcacao.nsr(),
                marcacao.status(),
                marcacao.justificativa(),
                marcacao.motivoDesconsideracao(),
                marcacao.dataRegistro()
        );
    }

    public static Marcacao toDomain(MarcacaoDocument document) {
        return new Marcacao(
                document.id(),
                document.vinculoId(),
                document.dataHora(),
                document.origem(),
                document.nsr(),
                document.status(),
                document.justificativa(),
                document.motivoDesconsideracao(),
                document.dataRegistro()
        );
    }

    public MarcacaoDocument desconsiderar(Marcacao marcacao) {
        return new MarcacaoDocument(id, vinculoId, dataHora, origem, nsr, marcacao.status(),
                justificativa, marcacao.motivoDesconsideracao(), dataRegistro);
    }
}
