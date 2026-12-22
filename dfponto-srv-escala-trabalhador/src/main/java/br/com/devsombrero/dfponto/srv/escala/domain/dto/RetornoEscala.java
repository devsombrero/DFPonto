package br.com.devsombrero.dfponto.srv.escala.domain.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RetornoEscala(
        String id,
        String vinculoId,
        String jornadaId,
        LocalDate dataInicio,
        LocalDate dataFim,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
