package br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.ApagarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.TipoEventoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.mapper.CargoMapper;
import org.springframework.stereotype.Component;

@Component
public class ApagarCargoUseCase implements ApagarCargoInputPort {

    private final CargoPersistenceOutputPort cargoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarCargoUseCase(
            final CargoPersistenceOutputPort cargoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.cargoPersistenceOutputPort = cargoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(String id) {

        logger.info(getClass(), "Iniciando exclusão do cargo: " + id);

        RetornoCargo cargo = cargoPersistenceOutputPort.buscarPorId(id)
                .map(CargoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Exclusão recusada: cargo não encontrado: " + id);
                    return new EntidadeNotFoundException("Cargo não encontrado: " + id);
                });

        cargoPersistenceOutputPort.deletar(id);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoCargo.CARGO_REMOVIDO, id, cargo)
        );

        logger.info(getClass(), "Cargo excluído com sucesso: " + id);
    }
}
