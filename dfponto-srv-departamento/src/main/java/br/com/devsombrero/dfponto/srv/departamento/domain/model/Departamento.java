package br.com.devsombrero.dfponto.srv.departamento.domain.model;

import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;

import java.time.LocalDateTime;

public record Departamento(
        String id,
        String nome,
        String codigo,
        String descricao,
        String centroCusto,
        StatusDepartamento status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public Departamento(
            String nome,
            String codigo,
            String descricao,
            String centroCusto,
            StatusDepartamento status
    ) {
        this(null, nome, codigo, descricao, centroCusto, status, null, null);
    }

    public Departamento comStatus(StatusDepartamento novoStatus) {
        return new Departamento(id, nome, codigo, descricao, centroCusto, novoStatus, dataCriacao, dataAtualizacao);
    }
}
