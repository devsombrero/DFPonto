package br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;

import java.util.Optional;

public interface ReferenciaPersistenceOutputPort {

    Optional<Referencia> buscar(TipoReferencia tipo, String id);

    void salvar(Referencia referencia);

    void remover(TipoReferencia tipo, String id);
}
