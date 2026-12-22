package br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;

import java.time.LocalDate;

public interface BuscarApuracaoInputPort {

    RetornoApuracao buscarPorId(String id);

    RetornoApuracao buscarPorData(String vinculoId, LocalDate data);

    Paginado<RetornoApuracao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    );
}
