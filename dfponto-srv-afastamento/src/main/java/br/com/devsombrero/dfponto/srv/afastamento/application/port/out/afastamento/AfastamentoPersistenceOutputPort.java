package br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;

import java.util.List;

public interface AfastamentoPersistenceOutputPort
        extends CrudPersistenceOutputPort<Afastamento, String> {

    List<Afastamento> buscarPorVinculoId(String vinculoId);
}
