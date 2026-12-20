package br.com.devsombrero.dfponto.srv.vinculo.domain.service;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;

import java.time.LocalDate;
import java.util.List;

public interface VinculoService {

    Paginado<RetornoVinculo> buscarPaginado(int tamanhoPagina, int paginaAtual);

    RetornoVinculo cadastrar(Vinculo vinculo);

    RetornoVinculo buscarPorId(String id);

    List<RetornoVinculo> buscarPorTrabalhadorId(String trabalhadorId);

    RetornoVinculo atualizar(String id, Vinculo vinculo);

    RetornoVinculo desligar(String id, LocalDate dataDemissao, String motivoDesligamento);

    void apagar(String id);
}
