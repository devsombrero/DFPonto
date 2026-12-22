package br.com.devsombrero.dfponto.srv.marcacao.domain.service;

import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;

import java.time.LocalDate;

public interface MarcacaoService {

    RetornoMarcacao registrar(Marcacao marcacao);

    RetornoMarcacao buscarPorId(String id);

    Paginado<RetornoMarcacao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    );

    RetornoMarcacao desconsiderar(String id, String justificativa);
}
