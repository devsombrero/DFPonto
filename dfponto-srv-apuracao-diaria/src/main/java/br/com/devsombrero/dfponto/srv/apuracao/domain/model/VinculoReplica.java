package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import java.time.LocalDate;

public record VinculoReplica(String id, LocalDate dataAdmissao, LocalDate dataDemissao) {

    public boolean contratadoEm(LocalDate data) {
        return (dataAdmissao == null || !data.isBefore(dataAdmissao))
                && (dataDemissao == null || !data.isAfter(dataDemissao));
    }
}
