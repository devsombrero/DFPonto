package br.com.devsombrero.dfponto.srv.afastamento.domain.service;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;

import java.util.List;

public interface AfastamentoService {

    Paginado<RetornoAfastamento> buscarPaginado(int tamanhoPagina, int paginaAtual);

    RetornoAfastamento cadastrar(Afastamento afastamento);

    RetornoAfastamento buscarPorId(String id);

    List<RetornoAfastamento> buscarPorVinculoId(String vinculoId);

    RetornoAfastamento atualizar(String id, Afastamento afastamento);

    RetornoAfastamento cancelar(String id, String motivo);
}
