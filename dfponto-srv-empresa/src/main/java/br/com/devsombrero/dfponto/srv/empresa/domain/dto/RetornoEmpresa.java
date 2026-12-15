package br.com.devsombrero.dfponto.srv.empresa.domain.dto;

import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Endereco;

import java.time.LocalDateTime;

public record RetornoEmpresa(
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
}
