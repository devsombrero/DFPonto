package br.com.devsombrero.dfponto.srv.ferias.domain.service;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;

import java.util.List;

public interface FeriasService {

    Paginado<RetornoFerias> buscarPaginado(int tamanhoPagina, int paginaAtual);

    RetornoFerias cadastrar(Ferias ferias);

    RetornoFerias buscarPorId(String id);

    List<RetornoFerias> buscarPorVinculoId(String vinculoId);

    RetornoFerias atualizar(String id, Ferias ferias);

    RetornoFerias cancelar(String id, String motivo);
}
