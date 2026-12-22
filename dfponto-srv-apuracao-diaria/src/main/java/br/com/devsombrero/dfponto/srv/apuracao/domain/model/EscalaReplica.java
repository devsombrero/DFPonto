package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import java.time.LocalDate;

public record EscalaReplica(String id, String vinculoId, String jornadaId, LocalDate dataInicio, LocalDate dataFim) {

    public boolean vigenteEm(LocalDate data) {
        return !data.isBefore(dataInicio) && (dataFim == null || !data.isAfter(dataFim));
    }
}
