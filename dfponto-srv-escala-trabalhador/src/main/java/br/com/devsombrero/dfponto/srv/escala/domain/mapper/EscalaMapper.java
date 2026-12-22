package br.com.devsombrero.dfponto.srv.escala.domain.mapper;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;

public final class EscalaMapper {

    private EscalaMapper() {
    }

    public static RetornoEscala toResponse(Escala escala) {
        return new RetornoEscala(
                escala.id(),
                escala.vinculoId(),
                escala.jornadaId(),
                escala.dataInicio(),
                escala.dataFim(),
                escala.dataCriacao(),
                escala.dataAtualizacao()
        );
    }
}
