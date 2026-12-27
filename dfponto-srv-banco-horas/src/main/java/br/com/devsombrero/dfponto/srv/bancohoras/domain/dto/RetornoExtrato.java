package br.com.devsombrero.dfponto.srv.bancohoras.domain.dto;

import java.time.LocalDate;
import java.util.List;

public record RetornoExtrato(
        String vinculoId,
        LocalDate dataInicio,
        LocalDate dataFim,
        long saldoAnterior,
        List<ItemExtrato> lancamentos,
        long saldoFinal
) {
}
