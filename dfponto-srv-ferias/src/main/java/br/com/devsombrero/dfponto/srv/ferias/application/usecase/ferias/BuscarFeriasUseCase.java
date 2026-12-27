package br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.BuscarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.mapper.FeriasMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BuscarFeriasUseCase implements BuscarFeriasInputPort {

    private final FeriasPersistenceOutputPort feriasPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarFeriasUseCase(
            final FeriasPersistenceOutputPort feriasPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.feriasPersistenceOutputPort = feriasPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoFerias buscarPorId(String id) {
        logger.info(getClass(), "Buscando ferias por ID: " + id);
        return feriasPersistenceOutputPort.buscarPorId(id)
                .map(FeriasMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Férias não encontradas: " + id);
                    return new EntidadeNotFoundException("Férias não encontradas: " + id);
                });
    }

    @Override
    public List<RetornoFerias> buscarPorVinculoId(String vinculoId) {
        logger.info(getClass(), "Buscando ferias do vínculo: " + vinculoId);
        return feriasPersistenceOutputPort.buscarPorVinculoId(vinculoId).stream()
                .map(FeriasMapper::toResponse)
                .toList();
    }
}
