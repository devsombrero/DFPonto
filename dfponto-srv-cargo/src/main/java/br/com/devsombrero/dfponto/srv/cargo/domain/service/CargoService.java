package br.com.devsombrero.dfponto.srv.cargo.domain.service;

import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;

public interface CargoService {
    Paginado<RetornoCargo> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusCargo status);
    RetornoCargo cadastrar(Cargo cargo);
    RetornoCargo buscarPorId(String id);
    RetornoCargo atualizar(String id, Cargo cargo);
    void apagar(String id);
}
