package br.com.devsombrero.dfponto.srv.escala.application.port.out.referencia;

import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Referencia;

import java.util.Optional;

public interface ReferenciaPersistenceOutputPort {

    Optional<Referencia> buscar(TipoReferencia tipo, String id);

    void salvar(Referencia referencia);

    void remover(TipoReferencia tipo, String id);
}
