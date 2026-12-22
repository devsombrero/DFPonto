package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;

import java.time.LocalDate;

public record PeriodoReplica(String id, String vinculoId, TipoPeriodo tipo, LocalDate dataInicio, LocalDate dataFim) {
}
