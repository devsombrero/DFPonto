package br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;

public interface CargoPersistenceOutputPort
        extends CrudPersistenceOutputPort<Cargo, String> {
    Paginado<Cargo> buscarPaginadoPorStatus(StatusCargo status, int tamanhoPagina, int paginaAtual);
    boolean existePorNome(String nome);
    boolean existePorNomeEIdDiferente(String nome, String id);
}
