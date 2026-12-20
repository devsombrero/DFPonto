package br.com.devsombrero.dfponto.srv.cargo.domain.dto;

import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;

import java.time.LocalDateTime;

public record RetornoCargo(
        String id,
        String nome,
        String cbo,
        String descricao,
        String nivel,
        StatusCargo status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
