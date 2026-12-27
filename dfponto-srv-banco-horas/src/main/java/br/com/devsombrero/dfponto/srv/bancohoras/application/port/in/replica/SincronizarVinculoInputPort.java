package br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;

public interface SincronizarVinculoInputPort {

    void atualizar(VinculoReplica vinculo);

    void remover(String id);
}
