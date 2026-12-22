package br.com.devsombrero.dfponto.srv.escala.application.port.in.referencia;

import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Referencia;

public interface SincronizarReferenciaInputPort {

    void atualizar(Referencia referencia);

    void remover(TipoReferencia tipo, String id);
}
