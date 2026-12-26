package br.com.devsombrero.dfponto.srv.afastamento.domain.mapper;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;

public final class AfastamentoMapper {

    private AfastamentoMapper() {
    }

    public static RetornoAfastamento toResponse(Afastamento afastamento) {
        return new RetornoAfastamento(
                afastamento.id(),
                afastamento.vinculoId(),
                afastamento.tipo(),
                afastamento.dataInicio(),
                afastamento.dataFim(),
                afastamento.cid(),
                afastamento.observacao(),
                afastamento.status(),
                afastamento.motivoCancelamento(),
                afastamento.dataCriacao(),
                afastamento.dataAtualizacao()
        );
    }
}
