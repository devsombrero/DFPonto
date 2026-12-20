package br.com.devsombrero.dfponto.srv.vinculo.application.port.in.referencia;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Referencia;

public interface SincronizarReferenciaInputPort {

    void atualizar(Referencia referencia);

    void remover(TipoReferencia tipo, String id);
}
