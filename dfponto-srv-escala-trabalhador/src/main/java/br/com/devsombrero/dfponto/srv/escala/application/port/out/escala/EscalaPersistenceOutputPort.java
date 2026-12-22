package br.com.devsombrero.dfponto.srv.escala.application.port.out.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;

import java.util.List;

public interface EscalaPersistenceOutputPort
        extends CrudPersistenceOutputPort<Escala, String> {

    List<Escala> buscarPorVinculoId(String vinculoId);
}
