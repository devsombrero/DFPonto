package br.com.devsombrero.dfponto.srv.ferias.domain.dto;

import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RetornoFerias(
        String id,
        String vinculoId,
        LocalDate periodoAquisitivoInicio,
        LocalDate periodoAquisitivoFim,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer dias,
        Integer diasAbono,
        String observacao,
        StatusFerias status,
        String motivoCancelamento,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
