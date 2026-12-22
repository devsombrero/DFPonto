package br.com.devsombrero.dfponto.srv.marcacao.application.port.in.vinculo;

import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;

public interface SincronizarVinculoInputPort {

    void atualizar(VinculoReplica vinculo);

    void remover(String id);
}
