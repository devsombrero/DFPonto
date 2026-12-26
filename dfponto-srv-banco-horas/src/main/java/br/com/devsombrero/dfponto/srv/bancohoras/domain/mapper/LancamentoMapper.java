package br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;

public final class LancamentoMapper {

    private LancamentoMapper() {
    }

    public static RetornoLancamento toResponse(Lancamento lancamento) {
        return new RetornoLancamento(
                lancamento.id(),
                lancamento.vinculoId(),
                lancamento.data(),
                lancamento.tipo(),
                lancamento.minutos(),
                lancamento.origem(),
                lancamento.apuracaoId(),
                lancamento.justificativa(),
                lancamento.dataRegistro()
        );
    }
}
