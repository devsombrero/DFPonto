package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.referencia.SincronizarReferenciaInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import org.springframework.stereotype.Component;

@Component
public class SincronizarReferenciaUseCase implements SincronizarReferenciaInputPort {

    private final ReferenciaPersistenceOutputPort referenciaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public SincronizarReferenciaUseCase(
            final ReferenciaPersistenceOutputPort referenciaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.referenciaPersistenceOutputPort = referenciaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public void atualizar(Referencia referencia) {
        referenciaPersistenceOutputPort.salvar(referencia);
        logger.info(getClass(), "Réplica atualizada: " + referencia.tipo() + " " + referencia.id());
    }

    @Override
    public void remover(TipoReferencia tipo, String id) {
        referenciaPersistenceOutputPort.remover(tipo, id);
        logger.info(getClass(), "Réplica removida: " + tipo + " " + id);
    }
}
