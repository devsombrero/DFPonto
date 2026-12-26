package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.replica;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica.SincronizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import org.springframework.stereotype.Component;

@Component
public class SincronizarVinculoUseCase implements SincronizarVinculoInputPort {

    private final VinculoReplicaOutputPort vinculos;

    public SincronizarVinculoUseCase(final VinculoReplicaOutputPort vinculos) {
        this.vinculos = vinculos;
    }

    @Override
    public void atualizar(VinculoReplica vinculo) {
        vinculos.salvar(vinculo);
    }

    @Override
    public void remover(String id) {
        vinculos.remover(id);
    }
}
