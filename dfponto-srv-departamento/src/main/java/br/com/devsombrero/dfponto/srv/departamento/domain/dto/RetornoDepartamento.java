package br.com.devsombrero.dfponto.srv.departamento.domain.dto;

import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;

import java.time.LocalDateTime;

public record RetornoDepartamento(
        String id,
        String nome,
        String codigo,
        String descricao,
        String centroCusto,
        StatusDepartamento status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
