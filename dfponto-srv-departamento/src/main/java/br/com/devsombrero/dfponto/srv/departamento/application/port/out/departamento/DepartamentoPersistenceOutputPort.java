package br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;

import java.util.Optional;

public interface DepartamentoPersistenceOutputPort
        extends CrudPersistenceOutputPort<Departamento, String> {
    Paginado<Departamento> buscarPaginadoPorStatus(StatusDepartamento status, int tamanhoPagina, int paginaAtual);
    Optional<Departamento> buscarPorCodigo(String codigo);
    boolean existePorCodigo(String codigo);
    boolean existePorCodigoEIdDiferente(String codigo, String id);
}
