package br.com.devsombrero.dfponto.srv.escala.application.usecase.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.ApagarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.mapper.EscalaMapper;
import org.springframework.stereotype.Component;

@Component
public class ApagarEscalaUseCase implements ApagarEscalaInputPort {

    private final EscalaPersistenceOutputPort escalaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarEscalaUseCase(
            final EscalaPersistenceOutputPort escalaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.escalaPersistenceOutputPort = escalaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(String id) {
        logger.info(getClass(), "Iniciando exclusão da escala: " + id);
        RetornoEscala escala = escalaPersistenceOutputPort.buscarPorId(id)
                .map(EscalaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Exclusão recusada: escala não encontrada: " + id);
                    return new EntidadeNotFoundException("Escala não encontrada: " + id);
                });
        escalaPersistenceOutputPort.deletar(id);
        eventoOutputPort.publicar(Evento.de(TipoEventoEscala.ESCALA_REMOVIDA, id, escala));
        logger.info(getClass(), "Escala excluída com sucesso: " + id);
    }
}
