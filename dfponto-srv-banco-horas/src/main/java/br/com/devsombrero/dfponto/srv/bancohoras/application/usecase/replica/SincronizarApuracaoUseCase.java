package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.replica;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica.SincronizarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.TipoEventoBancoHoras;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper.LancamentoMapper;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class SincronizarApuracaoUseCase implements SincronizarApuracaoInputPort {

    private final LancamentoPersistenceOutputPort persistence;
    private final EventoOutputPort eventoOutputPort;
    private final Clock clock;
    private final LoggerOutputPort logger;

    public SincronizarApuracaoUseCase(
            final LancamentoPersistenceOutputPort persistence,
            final EventoOutputPort eventoOutputPort,
            final Clock clock,
            final LoggerOutputPort logger
    ) {
        this.persistence = persistence;
        this.eventoOutputPort = eventoOutputPort;
        this.clock = clock;
        this.logger = logger;
    }

    @Override
    public void sincronizar(String apuracaoId, String vinculoId, LocalDate data, int saldoMinutos) {
        String id = Lancamento.idAutomatico(apuracaoId);
        Optional<Lancamento> atual = persistence.buscarPorId(id);
        if (saldoMinutos == 0) {
            atual.ifPresent(lancamento -> {
                persistence.remover(id);
                eventoOutputPort.publicar(Evento.de(
                        TipoEventoBancoHoras.LANCAMENTO_REMOVIDO, id, LancamentoMapper.toResponse(lancamento)));
                logger.info(getClass(), "Lançamento automático removido: " + id);
            });
            return;
        }
        if (atual.filter(lancamento -> lancamento.minutos() == saldoMinutos).isPresent()) {
            logger.info(getClass(), "Lançamento automático sem alteração: " + id);
            return;
        }
        Lancamento lancamento = persistence.salvar(
                Lancamento.automatico(apuracaoId, vinculoId, data, saldoMinutos, LocalDateTime.now(clock)));
        eventoOutputPort.publicar(Evento.de(
                TipoEventoBancoHoras.LANCAMENTO_REGISTRADO, id, LancamentoMapper.toResponse(lancamento)));
        logger.info(getClass(), "Lançamento automático registrado: " + id);
    }
}
