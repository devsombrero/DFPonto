package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import java.time.LocalDateTime;

public record MarcacaoReplica(String id, String vinculoId, LocalDateTime dataHora) {
}
