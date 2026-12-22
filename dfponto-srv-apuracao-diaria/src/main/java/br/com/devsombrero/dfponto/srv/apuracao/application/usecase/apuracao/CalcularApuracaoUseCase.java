package br.com.devsombrero.dfponto.srv.apuracao.application.usecase.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao.ApuracaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.apuracao.domain.event.TipoEventoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.mapper.ApuracaoMapper;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.CalculadoraApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.DiaJornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class CalcularApuracaoUseCase implements CalcularApuracaoInputPort {

    private final ReplicaPersistenceOutputPort replicas;
    private final ApuracaoPersistenceOutputPort apuracaoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final Clock clock;
    private final LoggerOutputPort logger;

    public CalcularApuracaoUseCase(
            final ReplicaPersistenceOutputPort replicas,
            final ApuracaoPersistenceOutputPort apuracaoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final Clock clock,
            final LoggerOutputPort logger
    ) {
        this.replicas = replicas;
        this.apuracaoPersistenceOutputPort = apuracaoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.clock = clock;
        this.logger = logger;
    }

    @Override
    public Optional<RetornoApuracao> calcular(String vinculoId, LocalDate data) {
        if (data.isAfter(LocalDate.now(clock))) {
            return Optional.empty();
        }
        Optional<JornadaReplica> jornada = replicas.buscarVinculo(vinculoId)
                .filter(vinculo -> vinculo.contratadoEm(data))
                .flatMap(vinculo -> replicas.buscarEscalaVigente(vinculoId, data))
                .flatMap(escala -> replicas.buscarJornada(escala.jornadaId()));
        Optional<DiaJornadaReplica> dia = jornada.flatMap(j -> j.dia(data.getDayOfWeek()));
        if (dia.isEmpty()) {
            logger.debug(getClass(), "Dia sem escala vigente não apurado: " + vinculoId + " " + data);
            removerApuracaoExistente(vinculoId, data);
            return Optional.empty();
        }
        RetornoApuracao retorno = ApuracaoMapper.toResponse(apuracaoPersistenceOutputPort.salvar(
                CalculadoraApuracao.calcular(
                        vinculoId,
                        data,
                        dia.get(),
                        jornada.get().toleranciaMinutos(),
                        replicas.buscarMarcacoes(vinculoId, data),
                        replicas.existePeriodo(vinculoId, TipoPeriodo.FERIAS, data),
                        replicas.existePeriodo(vinculoId, TipoPeriodo.AFASTAMENTO, data),
                        LocalDateTime.now(clock)
                )
        ));
        eventoOutputPort.publicar(Evento.de(TipoEventoApuracao.APURACAO_CALCULADA, retorno.id(), retorno));
        logger.info(getClass(), "Apuração calculada: " + retorno.id());
        return Optional.of(retorno);
    }

    private void removerApuracaoExistente(String vinculoId, LocalDate data) {
        String id = ApuracaoDiaria.idPara(vinculoId, data);
        apuracaoPersistenceOutputPort.buscarPorId(id).ifPresent(antiga -> {
            apuracaoPersistenceOutputPort.remover(id);
            eventoOutputPort.publicar(Evento.de(
                    TipoEventoApuracao.APURACAO_REMOVIDA, id, ApuracaoMapper.toResponse(antiga)));
            logger.info(getClass(), "Apuração removida, dia sem escala vigente: " + id);
        });
    }

    @Override
    public List<RetornoApuracao> calcularDia(LocalDate data) {
        return replicas.listarVinculos().stream()
                .map(vinculoId -> calcular(vinculoId, data))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<RetornoApuracao> calcularPeriodo(String vinculoId, LocalDate dataInicio, LocalDate dataFim) {
        LocalDate hoje = LocalDate.now(clock);
        LocalDate limite = dataFim == null || dataFim.isAfter(hoje) ? hoje : dataFim;
        List<RetornoApuracao> apuracoes = new ArrayList<>();
        for (LocalDate data = dataInicio; !data.isAfter(limite); data = data.plusDays(1)) {
            calcular(vinculoId, data).ifPresent(apuracoes::add);
        }
        return apuracoes;
    }
}
