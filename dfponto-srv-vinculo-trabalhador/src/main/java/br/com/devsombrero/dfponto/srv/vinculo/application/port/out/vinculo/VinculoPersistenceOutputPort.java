package br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.crud.CrudPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;

import java.util.List;

public interface VinculoPersistenceOutputPort
        extends CrudPersistenceOutputPort<Vinculo, String> {

    List<Vinculo> buscarPorTrabalhadorId(String trabalhadorId);

    boolean existeMatricula(String empresaId, String matricula, String idIgnorado);

    boolean existeVinculoAtivo(String trabalhadorId, String empresaId, String idIgnorado);
}
