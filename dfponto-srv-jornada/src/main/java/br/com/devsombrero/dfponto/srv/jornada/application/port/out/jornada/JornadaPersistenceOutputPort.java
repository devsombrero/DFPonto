package br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;

import java.util.Optional;

public interface JornadaPersistenceOutputPort
        extends CrudPersistenceOutputPort<Jornada, String> {
    Optional<Jornada> buscarPorDescricao(String descricao);
    boolean existePorDescricao(String descricao, String idIgnorado);
}
