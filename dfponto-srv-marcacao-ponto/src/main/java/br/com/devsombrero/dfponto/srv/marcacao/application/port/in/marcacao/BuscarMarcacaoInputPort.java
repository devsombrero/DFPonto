package br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;

import java.time.LocalDate;

public interface BuscarMarcacaoInputPort {

    RetornoMarcacao buscarPorId(String id);

    Paginado<RetornoMarcacao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    );
}
