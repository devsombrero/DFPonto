package br.com.devsombrero.dfponto.srv.escala.domain.model;

import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;

public record Referencia(
        TipoReferencia tipo,
        String id,
        String nome,
        boolean ativa
) {
}
