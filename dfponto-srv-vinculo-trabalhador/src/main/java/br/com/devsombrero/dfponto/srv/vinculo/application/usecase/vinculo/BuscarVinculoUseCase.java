package br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.BuscarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BuscarVinculoUseCase implements BuscarVinculoInputPort {

    private final VinculoPersistenceOutputPort vinculoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarVinculoUseCase(
            final VinculoPersistenceOutputPort vinculoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.vinculoPersistenceOutputPort = vinculoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoVinculo buscarPorId(String id) {
        logger.info(getClass(), "Buscando vínculo por ID: " + id);
        return vinculoPersistenceOutputPort.buscarPorId(id)
                .map(VinculoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Vínculo não encontrado: " + id);
                    return new EntidadeNotFoundException("Vínculo não encontrado: " + id);
                });
    }

    @Override
    public List<RetornoVinculo> buscarPorTrabalhadorId(String trabalhadorId) {
        logger.info(getClass(), "Buscando vínculos do trabalhador: " + trabalhadorId);
        return vinculoPersistenceOutputPort.buscarPorTrabalhadorId(trabalhadorId).stream()
                .map(VinculoMapper::toResponse)
                .toList();
    }
}
