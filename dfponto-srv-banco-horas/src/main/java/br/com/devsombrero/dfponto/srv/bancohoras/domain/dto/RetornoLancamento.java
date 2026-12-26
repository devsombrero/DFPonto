package br.com.devsombrero.dfponto.srv.bancohoras.domain.dto;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.OrigemLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RetornoLancamento(
        String id,
        String vinculoId,
        LocalDate data,
        TipoLancamento tipo,
        int minutos,
        OrigemLancamento origem,
        String apuracaoId,
        String justificativa,
        LocalDateTime dataRegistro
) {
}
