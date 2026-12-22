package br.com.devsombrero.dfponto.srv.marcacao.domain.mapper;

import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;

public final class MarcacaoMapper {

    private MarcacaoMapper() {
    }

    public static RetornoMarcacao toResponse(Marcacao marcacao) {
        return new RetornoMarcacao(
                marcacao.id(),
                marcacao.vinculoId(),
                marcacao.dataHora(),
                marcacao.origem(),
                marcacao.nsr(),
                marcacao.status(),
                marcacao.justificativa(),
                marcacao.motivoDesconsideracao(),
                marcacao.dataRegistro()
        );
    }
}
