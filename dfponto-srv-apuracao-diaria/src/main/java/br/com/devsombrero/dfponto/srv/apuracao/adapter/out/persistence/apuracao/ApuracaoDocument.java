package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.SituacaoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Document("apuracoes")
@CompoundIndex(name = ApuracaoDocument.INDICE_VINCULO_DATA, def = "{'vinculoId': 1, 'data': 1}", unique = true)
public record ApuracaoDocument(
        @Id
        String id,
        String vinculoId,
        LocalDate data,
        List<LocalTime> marcacoes,
        int minutosPrevistos,
        int minutosTrabalhados,
        int minutosExtras,
        int minutosAtraso,
        int saldoMinutos,
        SituacaoApuracao situacao,
        boolean inconsistente,
        LocalDateTime dataCalculo
) {

    public static final String INDICE_VINCULO_DATA = "uk_apuracao_vinculo_data";

    public static ApuracaoDocument fromDomain(ApuracaoDiaria apuracao) {
        return new ApuracaoDocument(apuracao.id(), apuracao.vinculoId(), apuracao.data(), apuracao.marcacoes(),
                apuracao.minutosPrevistos(), apuracao.minutosTrabalhados(), apuracao.minutosExtras(),
                apuracao.minutosAtraso(), apuracao.saldoMinutos(), apuracao.situacao(), apuracao.inconsistente(),
                apuracao.dataCalculo());
    }

    public ApuracaoDiaria toDomain() {
        return new ApuracaoDiaria(id, vinculoId, data, marcacoes, minutosPrevistos, minutosTrabalhados,
                minutosExtras, minutosAtraso, saldoMinutos, situacao, inconsistente, dataCalculo);
    }
}
