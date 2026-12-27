package br.com.devsombrero.dfponto.srv.afastamento.application.port.in.referencia;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;

public interface SincronizarReferenciaInputPort {

    void atualizar(Referencia referencia);

    void remover(TipoReferencia tipo, String id);
}
