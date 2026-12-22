package br.com.devsombrero.dfponto.srv.marcacao.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.vinculo.SincronizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import org.springframework.stereotype.Component;

@Component
public class SincronizarVinculoUseCase implements SincronizarVinculoInputPort {

    private final VinculoReplicaOutputPort vinculoReplicaOutputPort;
    private final LoggerOutputPort logger;

    public SincronizarVinculoUseCase(
            final VinculoReplicaOutputPort vinculoReplicaOutputPort,
            final LoggerOutputPort logger
    ) {
        this.vinculoReplicaOutputPort = vinculoReplicaOutputPort;
        this.logger = logger;
    }

    @Override
    public void atualizar(VinculoReplica vinculo) {
        vinculoReplicaOutputPort.salvar(vinculo);
        logger.info(getClass(), "Réplica de vínculo atualizada: " + vinculo.id());
    }

    @Override
    public void remover(String id) {
        vinculoReplicaOutputPort.remover(id);
        logger.info(getClass(), "Réplica de vínculo removida: " + id);
    }
}
