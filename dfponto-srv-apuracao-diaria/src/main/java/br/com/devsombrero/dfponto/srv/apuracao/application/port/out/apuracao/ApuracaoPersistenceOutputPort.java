package br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;

import java.time.LocalDate;
import java.util.Optional;

public interface ApuracaoPersistenceOutputPort {

    Optional<ApuracaoDiaria> buscarPorId(String id);

    Optional<ApuracaoDiaria> buscarPorVinculoEData(String vinculoId, LocalDate data);

    Paginado<ApuracaoDiaria> buscarPorPeriodo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    );

    ApuracaoDiaria salvar(ApuracaoDiaria apuracao);

    void remover(String id);
}
