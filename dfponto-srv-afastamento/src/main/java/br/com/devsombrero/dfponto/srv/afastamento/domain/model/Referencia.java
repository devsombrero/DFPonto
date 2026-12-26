package br.com.devsombrero.dfponto.srv.afastamento.domain.model;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;

public record Referencia(
        TipoReferencia tipo,
        String id,
        String nome,
        boolean ativa
) {
}
