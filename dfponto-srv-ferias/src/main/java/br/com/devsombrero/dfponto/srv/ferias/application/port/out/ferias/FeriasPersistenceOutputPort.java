package br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;

import java.util.List;

public interface FeriasPersistenceOutputPort
        extends CrudPersistenceOutputPort<Ferias, String> {

    List<Ferias> buscarPorVinculoId(String vinculoId);
}
