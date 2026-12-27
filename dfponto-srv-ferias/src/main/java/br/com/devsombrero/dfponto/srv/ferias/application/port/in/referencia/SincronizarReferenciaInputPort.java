package br.com.devsombrero.dfponto.srv.ferias.application.port.in.referencia;

import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Referencia;

public interface SincronizarReferenciaInputPort {

    void atualizar(Referencia referencia);

    void remover(TipoReferencia tipo, String id);
}
