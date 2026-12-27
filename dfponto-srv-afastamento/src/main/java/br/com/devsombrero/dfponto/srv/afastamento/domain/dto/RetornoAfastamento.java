package br.com.devsombrero.dfponto.srv.afastamento.domain.dto;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RetornoAfastamento(
        String id,
        String vinculoId,
        TipoAfastamento tipo,
        LocalDate dataInicio,
        LocalDate dataFim,
        String cid,
        String observacao,
        StatusAfastamento status,
        String motivoCancelamento,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
