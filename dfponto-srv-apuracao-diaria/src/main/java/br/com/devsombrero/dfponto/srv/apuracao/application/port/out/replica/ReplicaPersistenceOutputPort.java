package br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReplicaPersistenceOutputPort {

    Optional<VinculoReplica> buscarVinculo(String id);

    List<String> listarVinculos();

    void salvarVinculo(VinculoReplica vinculo);

    void removerVinculo(String id);

    Optional<JornadaReplica> buscarJornada(String id);

    void salvarJornada(JornadaReplica jornada);

    void removerJornada(String id);

    Optional<EscalaReplica> buscarEscala(String id);

    Optional<EscalaReplica> buscarEscalaVigente(String vinculoId, LocalDate data);

    List<EscalaReplica> buscarEscalasDoVinculo(String vinculoId);

    List<EscalaReplica> buscarEscalasDaJornada(String jornadaId);

    void salvarEscala(EscalaReplica escala);

    void removerEscala(String id);

    List<LocalTime> buscarMarcacoes(String vinculoId, LocalDate data);

    void salvarMarcacao(MarcacaoReplica marcacao);

    void removerMarcacao(String id);

    Optional<PeriodoReplica> buscarPeriodo(String id);

    boolean existePeriodo(String vinculoId, TipoPeriodo tipo, LocalDate data);

    void salvarPeriodo(PeriodoReplica periodo);

    void removerPeriodo(String id);
}
