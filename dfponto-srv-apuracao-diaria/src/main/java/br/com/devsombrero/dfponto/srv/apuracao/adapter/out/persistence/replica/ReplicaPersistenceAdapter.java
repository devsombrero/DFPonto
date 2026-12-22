package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReplicaPersistenceAdapter implements ReplicaPersistenceOutputPort {

    private final VinculoReplicaMongoRepository vinculos;
    private final JornadaReplicaMongoRepository jornadas;
    private final EscalaReplicaMongoRepository escalas;
    private final MarcacaoReplicaMongoRepository marcacoes;
    private final PeriodoReplicaMongoRepository periodos;

    @Override
    public Optional<VinculoReplica> buscarVinculo(String id) {
        return vinculos.findById(id).map(VinculoReplicaDocument::toDomain);
    }

    @Override
    public List<String> listarVinculos() {
        return vinculos.findAll().stream().map(VinculoReplicaDocument::id).toList();
    }

    @Override
    public void salvarVinculo(VinculoReplica vinculo) {
        vinculos.save(VinculoReplicaDocument.fromDomain(vinculo));
    }

    @Override
    public void removerVinculo(String id) {
        vinculos.deleteById(id);
    }

    @Override
    public Optional<JornadaReplica> buscarJornada(String id) {
        return jornadas.findById(id).map(JornadaReplicaDocument::toDomain);
    }

    @Override
    public void salvarJornada(JornadaReplica jornada) {
        jornadas.save(JornadaReplicaDocument.fromDomain(jornada));
    }

    @Override
    public void removerJornada(String id) {
        jornadas.deleteById(id);
    }

    @Override
    public Optional<EscalaReplica> buscarEscala(String id) {
        return escalas.findById(id).map(EscalaReplicaDocument::toDomain);
    }

    @Override
    public Optional<EscalaReplica> buscarEscalaVigente(String vinculoId, LocalDate data) {
        return escalas.findFirstByVinculoIdAndDataInicioLessThanEqualOrderByDataInicioDesc(vinculoId, data)
                .map(EscalaReplicaDocument::toDomain)
                .filter(escala -> escala.vigenteEm(data));
    }

    @Override
    public List<EscalaReplica> buscarEscalasDoVinculo(String vinculoId) {
        return escalas.findByVinculoId(vinculoId).stream().map(EscalaReplicaDocument::toDomain).toList();
    }

    @Override
    public List<EscalaReplica> buscarEscalasDaJornada(String jornadaId) {
        return escalas.findByJornadaId(jornadaId).stream().map(EscalaReplicaDocument::toDomain).toList();
    }

    @Override
    public void salvarEscala(EscalaReplica escala) {
        escalas.save(EscalaReplicaDocument.fromDomain(escala));
    }

    @Override
    public void removerEscala(String id) {
        escalas.deleteById(id);
    }

    @Override
    public List<LocalTime> buscarMarcacoes(String vinculoId, LocalDate data) {
        return marcacoes.buscarNoIntervalo(
                        vinculoId, data.atStartOfDay(), data.plusDays(1).atStartOfDay())
                .stream()
                .map(marcacao -> marcacao.dataHora().toLocalTime())
                .toList();
    }

    @Override
    public void salvarMarcacao(MarcacaoReplica marcacao) {
        marcacoes.save(MarcacaoReplicaDocument.fromDomain(marcacao));
    }

    @Override
    public void removerMarcacao(String id) {
        marcacoes.deleteById(id);
    }

    @Override
    public Optional<PeriodoReplica> buscarPeriodo(String id) {
        return periodos.findById(id).map(PeriodoReplicaDocument::toDomain);
    }

    @Override
    public boolean existePeriodo(String vinculoId, TipoPeriodo tipo, LocalDate data) {
        return periodos.existeCobrindo(vinculoId, tipo, data);
    }

    @Override
    public void salvarPeriodo(PeriodoReplica periodo) {
        periodos.save(PeriodoReplicaDocument.fromDomain(periodo));
    }

    @Override
    public void removerPeriodo(String id) {
        periodos.deleteById(id);
    }
}
