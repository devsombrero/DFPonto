package br.com.devsombrero.dfponto.srv.jornada.domain.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RetornoJornada(
        String id,
        String descricao,
        Integer toleranciaMinutos,
        List<RetornoDiaJornada> dias,
        int cargaSemanalMinutos,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
