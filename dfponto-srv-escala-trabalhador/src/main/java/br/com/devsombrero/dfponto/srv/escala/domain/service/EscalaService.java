package br.com.devsombrero.dfponto.srv.escala.domain.service;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;

import java.time.LocalDate;
import java.util.List;

public interface EscalaService {

    Paginado<RetornoEscala> buscarPaginado(int tamanhoPagina, int paginaAtual);

    RetornoEscala cadastrar(Escala escala);

    RetornoEscala buscarPorId(String id);

    List<RetornoEscala> buscarPorVinculoId(String vinculoId);

    RetornoEscala buscarVigente(String vinculoId, LocalDate data);

    RetornoEscala atualizar(String id, Escala escala);

    void apagar(String id);
}
