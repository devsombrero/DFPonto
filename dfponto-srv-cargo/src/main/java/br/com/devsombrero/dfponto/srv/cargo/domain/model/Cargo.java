package br.com.devsombrero.dfponto.srv.cargo.domain.model;

import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;

import java.time.LocalDateTime;

public record Cargo(
        String id,
        String nome,
        String cbo,
        String descricao,
        String nivel,
        StatusCargo status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public Cargo(
            String nome,
            String cbo,
            String descricao,
            String nivel,
            StatusCargo status
    ) {
        this(null, nome, cbo, descricao, nivel, status, null, null);
    }

    public Cargo comStatus(StatusCargo novoStatus) {
        return new Cargo(id, nome, cbo, descricao, nivel, novoStatus, dataCriacao, dataAtualizacao);
    }
}
