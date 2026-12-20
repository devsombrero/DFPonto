package br.com.devsombrero.dfponto.srv.vinculo.domain.model;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;

public record Referencia(
        TipoReferencia tipo,
        String id,
        String nome,
        boolean ativa
) {
}
