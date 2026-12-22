package br.com.devsombrero.dfponto.srv.apuracao.application.usecase.replica;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.replica.SincronizarReplicasInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class SincronizarReplicasUseCase implements SincronizarReplicasInputPort {

    private final ReplicaPersistenceOutputPort replicas;
    private final CalcularApuracaoInputPort calcularApuracaoInputPort;

    public SincronizarReplicasUseCase(
            final ReplicaPersistenceOutputPort replicas,
            final CalcularApuracaoInputPort calcularApuracaoInputPort
    ) {
        this.replicas = replicas;
        this.calcularApuracaoInputPort = calcularApuracaoInputPort;
    }

    @Override
    public void atualizarVinculo(VinculoReplica vinculo) {
        boolean alterado = replicas.buscarVinculo(vinculo.id()).filter(vinculo::equals).isEmpty();
        replicas.salvarVinculo(vinculo);
        if (alterado) {
            recalcular(replicas.buscarEscalasDoVinculo(vinculo.id()));
        }
    }

    @Override
    public void removerVinculo(String id) {
        replicas.removerVinculo(id);
        recalcular(replicas.buscarEscalasDoVinculo(id));
    }

    @Override
    public void atualizarJornada(JornadaReplica jornada) {
        boolean alterada = replicas.buscarJornada(jornada.id()).filter(jornada::equals).isEmpty();
        replicas.salvarJornada(jornada);
        if (alterada) {
            recalcular(replicas.buscarEscalasDaJornada(jornada.id()));
        }
    }

    @Override
    public void removerJornada(String id) {
        replicas.removerJornada(id);
        recalcular(replicas.buscarEscalasDaJornada(id));
    }

    private void recalcular(List<EscalaReplica> escalas) {
        escalas.forEach(escala ->
                calcularApuracaoInputPort.calcularPeriodo(escala.vinculoId(), escala.dataInicio(), escala.dataFim()));
    }

    @Override
    public void atualizarEscala(EscalaReplica escala) {
        LocalDate inicio = escala.dataInicio();
        LocalDate fim = escala.dataFim();
        EscalaReplica anterior = replicas.buscarEscala(escala.id()).orElse(null);
        if (anterior != null) {
            inicio = maisCedo(inicio, anterior.dataInicio());
            fim = fimMaisTarde(fim, anterior.dataFim());
        }
        replicas.salvarEscala(escala);
        calcularApuracaoInputPort.calcularPeriodo(escala.vinculoId(), inicio, fim);
    }

    @Override
    public void removerEscala(String id) {
        Optional<EscalaReplica> anterior = replicas.buscarEscala(id);
        replicas.removerEscala(id);
        anterior.ifPresent(escala ->
                calcularApuracaoInputPort.calcularPeriodo(escala.vinculoId(), escala.dataInicio(), escala.dataFim()));
    }

    @Override
    public void registrarMarcacao(MarcacaoReplica marcacao) {
        replicas.salvarMarcacao(marcacao);
        calcularApuracaoInputPort.calcular(marcacao.vinculoId(), marcacao.dataHora().toLocalDate());
    }

    @Override
    public void removerMarcacao(MarcacaoReplica marcacao) {
        replicas.removerMarcacao(marcacao.id());
        calcularApuracaoInputPort.calcular(marcacao.vinculoId(), marcacao.dataHora().toLocalDate());
    }

    @Override
    public void atualizarPeriodo(PeriodoReplica periodo) {
        LocalDate inicio = periodo.dataInicio();
        LocalDate fim = periodo.dataFim();
        PeriodoReplica anterior = replicas.buscarPeriodo(periodo.id()).orElse(null);
        if (anterior != null) {
            inicio = maisCedo(inicio, anterior.dataInicio());
            fim = fimMaisTarde(fim, anterior.dataFim());
        }
        replicas.salvarPeriodo(periodo);
        calcularApuracaoInputPort.calcularPeriodo(periodo.vinculoId(), inicio, fim);
    }

    @Override
    public void removerPeriodo(String id) {
        replicas.buscarPeriodo(id).ifPresent(anterior -> {
            replicas.removerPeriodo(id);
            calcularApuracaoInputPort.calcularPeriodo(anterior.vinculoId(), anterior.dataInicio(), anterior.dataFim());
        });
    }

    static LocalDate maisCedo(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }

    static LocalDate fimMaisTarde(LocalDate a, LocalDate b) {
        if (a == null || b == null) {
            return null;
        }
        return a.isAfter(b) ? a : b;
    }
}
