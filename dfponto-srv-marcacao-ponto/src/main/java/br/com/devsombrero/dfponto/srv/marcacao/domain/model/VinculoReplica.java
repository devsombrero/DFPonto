package br.com.devsombrero.dfponto.srv.marcacao.domain.model;

import java.time.LocalDate;

public record VinculoReplica(
        String id,
        String matricula,
        LocalDate dataAdmissao,
        boolean ativo
) {
}
