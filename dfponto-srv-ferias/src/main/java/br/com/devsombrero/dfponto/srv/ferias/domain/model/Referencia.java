package br.com.devsombrero.dfponto.srv.ferias.domain.model;

import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;

public record Referencia(
        TipoReferencia tipo,
        String id,
        String nome,
        boolean ativa
) {
}
