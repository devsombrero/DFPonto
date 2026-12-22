package br.com.devsombrero.dfponto.srv.apuracao.domain.dto;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.SituacaoApuracao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record RetornoApuracao(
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
}
