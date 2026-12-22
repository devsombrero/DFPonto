package br.com.devsombrero.dfponto.srv.jornada.domain.service;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;

public interface JornadaService {
    Paginado<RetornoJornada> buscarPaginado(int tamanhoPagina, int paginaAtual);
    RetornoJornada cadastrar(Jornada jornada);
    RetornoJornada buscarPorId(String id);
    RetornoJornada buscarPorDescricao(String descricao);
    RetornoJornada atualizar(String id, Jornada jornada);
    void apagar(String id);
}
