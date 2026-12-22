package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.SituacaoApuracao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record ApuracaoDiaria(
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

    public static String idPara(String vinculoId, LocalDate data) {
        return vinculoId + "_" + data;
    }
}
