package br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.ApagarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.jornada.domain.event.TipoEventoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.domain.mapper.JornadaMapper;
import org.springframework.stereotype.Component;

@Component
public class ApagarJornadaUseCase implements ApagarJornadaInputPort {

    private final JornadaPersistenceOutputPort jornadaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarJornadaUseCase(
            final JornadaPersistenceOutputPort jornadaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.jornadaPersistenceOutputPort = jornadaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(String id) {

        logger.info(getClass(), "Iniciando exclusão da jornada: " + id);

        RetornoJornada jornada = jornadaPersistenceOutputPort.buscarPorId(id)
                .map(JornadaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Exclusão recusada: jornada não encontrada: " + id);
                    return new EntidadeNotFoundException("Jornada não encontrada: " + id);
                });

        jornadaPersistenceOutputPort.deletar(id);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoJornada.JORNADA_REMOVIDA, id, jornada)
        );

        logger.info(getClass(), "Jornada excluída com sucesso: " + id);
    }
}
