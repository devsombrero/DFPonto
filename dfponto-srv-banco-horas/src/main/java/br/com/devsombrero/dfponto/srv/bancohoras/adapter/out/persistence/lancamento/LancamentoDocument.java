package br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.OrigemLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document("lancamentos")
@CompoundIndex(name = "vinculo_data", def = "{'vinculoId': 1, 'data': 1}")
public record LancamentoDocument(
        @Id String id,
        String vinculoId,
        LocalDate data,
        TipoLancamento tipo,
        int minutos,
        OrigemLancamento origem,
        String apuracaoId,
        String justificativa,
        LocalDateTime dataRegistro
) {
    public static LancamentoDocument fromDomain(Lancamento lancamento) {
        return new LancamentoDocument(
                lancamento.id(),
                lancamento.vinculoId(),
                lancamento.data(),
                lancamento.tipo(),
                lancamento.minutos(),
                lancamento.origem(),
                lancamento.apuracaoId(),
                lancamento.justificativa(),
                lancamento.dataRegistro()
        );
    }

    public Lancamento toDomain() {
        return new Lancamento(id, vinculoId, data, tipo, minutos, origem, apuracaoId, justificativa, dataRegistro);
    }
}
