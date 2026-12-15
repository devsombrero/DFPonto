package br.com.devsombrero.dfponto.srv.empresa.domain.model;

import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;

import java.time.LocalDateTime;

public record Empresa(
        String id,
        String razaoSocial,
        String nomeFantasia,
        String cnpj,
        String inscricaoEstadual,
        String email,
        String telefone,
        Endereco endereco,
        StatusEmpresa status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public Empresa(
            String razaoSocial,
            String nomeFantasia,
            String cnpj,
            String inscricaoEstadual,
            String email,
            String telefone,
            Endereco endereco,
            StatusEmpresa status
    ) {
        this(null, razaoSocial, nomeFantasia, cnpj, inscricaoEstadual,
                email, telefone, endereco, status, null, null);
    }

    public Empresa comStatus(StatusEmpresa novoStatus) {
        return new Empresa(id, razaoSocial, nomeFantasia, cnpj, inscricaoEstadual,
                email, telefone, endereco, novoStatus, dataCriacao, dataAtualizacao);
    }
}
