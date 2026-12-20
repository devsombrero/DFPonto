package br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.BuscarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.mapper.CargoMapper;
import org.springframework.stereotype.Component;

@Component
public class BuscarCargoUseCase implements BuscarCargoInputPort {

    private final CargoPersistenceOutputPort cargoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarCargoUseCase(
            final CargoPersistenceOutputPort cargoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.cargoPersistenceOutputPort = cargoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoCargo buscarPorId(String id) {

        logger.info(getClass(), "Buscando cargo por ID: " + id);

        return cargoPersistenceOutputPort.buscarPorId(id)
                .map(CargoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Cargo não encontrado: " + id);
                    return new EntidadeNotFoundException("Cargo não encontrado: " + id);
                });
    }
}
