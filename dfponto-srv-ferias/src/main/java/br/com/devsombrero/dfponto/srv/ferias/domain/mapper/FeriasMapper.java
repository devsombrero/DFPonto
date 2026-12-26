package br.com.devsombrero.dfponto.srv.ferias.domain.mapper;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;

public final class FeriasMapper {
    private FeriasMapper() {
    }

    public static RetornoFerias toResponse(Ferias ferias) {
        return new RetornoFerias(
                ferias.id(),
                ferias.vinculoId(),
                ferias.periodoAquisitivoInicio(),
                ferias.periodoAquisitivoFim(),
                ferias.dataInicio(),
                ferias.dataFim(),
                ferias.dias(),
                ferias.diasAbono(),
                ferias.observacao(),
                ferias.status(),
                ferias.motivoCancelamento(),
                ferias.dataCriacao(),
                ferias.dataAtualizacao()
        );
    }
}
