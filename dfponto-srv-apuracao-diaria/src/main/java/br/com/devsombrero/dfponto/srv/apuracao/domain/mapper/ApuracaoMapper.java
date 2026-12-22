package br.com.devsombrero.dfponto.srv.apuracao.domain.mapper;

import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;

public final class ApuracaoMapper {

    private ApuracaoMapper() {
    }

    public static RetornoApuracao toResponse(ApuracaoDiaria apuracao) {
        return new RetornoApuracao(
                apuracao.id(),
                apuracao.vinculoId(),
                apuracao.data(),
                apuracao.marcacoes(),
                apuracao.minutosPrevistos(),
                apuracao.minutosTrabalhados(),
                apuracao.minutosExtras(),
                apuracao.minutosAtraso(),
                apuracao.saldoMinutos(),
                apuracao.situacao(),
                apuracao.inconsistente(),
                apuracao.dataCalculo()
        );
    }
}
