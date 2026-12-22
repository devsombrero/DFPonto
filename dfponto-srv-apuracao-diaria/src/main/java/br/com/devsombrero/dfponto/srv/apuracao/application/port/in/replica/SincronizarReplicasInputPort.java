package br.com.devsombrero.dfponto.srv.apuracao.application.port.in.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;

public interface SincronizarReplicasInputPort {

    void atualizarVinculo(VinculoReplica vinculo);

    void removerVinculo(String id);

    void atualizarJornada(JornadaReplica jornada);

    void removerJornada(String id);

    void atualizarEscala(EscalaReplica escala);

    void removerEscala(String id);

    void registrarMarcacao(MarcacaoReplica marcacao);

    void removerMarcacao(MarcacaoReplica marcacao);

    void atualizarPeriodo(PeriodoReplica periodo);

    void removerPeriodo(String id);
}
