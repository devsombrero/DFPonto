package br.com.devsombrero.dfponto.srv.apuracao.domain.service;

import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;

import java.time.LocalDate;
import java.util.List;

public interface ApuracaoService {

    RetornoApuracao buscarPorId(String id);

    RetornoApuracao buscarPorData(String vinculoId, LocalDate data);

    Paginado<RetornoApuracao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    );

    List<RetornoApuracao> reprocessar(String vinculoId, LocalDate dataInicio, LocalDate dataFim);
}
