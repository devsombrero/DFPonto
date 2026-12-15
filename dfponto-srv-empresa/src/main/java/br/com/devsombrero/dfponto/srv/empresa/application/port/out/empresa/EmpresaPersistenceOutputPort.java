package br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;

import java.util.Optional;

public interface EmpresaPersistenceOutputPort
        extends CrudPersistenceOutputPort<Empresa, String> {
    Optional<Empresa> buscarPorCnpj(String cnpj);
    boolean existePorCnpj(String cnpj);
    boolean existePorCnpjEIdDiferente(String cnpj, String id);
}
