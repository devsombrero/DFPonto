package br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo;

import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;

public interface BuscarCargoPaginadoInputPort {
    Paginado<RetornoCargo> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusCargo status);
}
