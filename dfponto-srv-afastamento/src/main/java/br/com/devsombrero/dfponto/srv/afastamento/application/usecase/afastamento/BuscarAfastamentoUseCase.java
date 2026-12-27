package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.BuscarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.mapper.AfastamentoMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BuscarAfastamentoUseCase implements BuscarAfastamentoInputPort {

    private final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarAfastamentoUseCase(
            final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.afastamentoPersistenceOutputPort = afastamentoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoAfastamento buscarPorId(String id) {
        logger.info(getClass(), "Buscando afastamento por ID: " + id);
        return afastamentoPersistenceOutputPort.buscarPorId(id)
                .map(AfastamentoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Afastamento não encontrado: " + id);
                    return new EntidadeNotFoundException("Afastamento não encontrado: " + id);
                });
    }

    @Override
    public List<RetornoAfastamento> buscarPorVinculoId(String vinculoId) {
        logger.info(getClass(), "Buscando afastamentos do vínculo: " + vinculoId);
        return afastamentoPersistenceOutputPort.buscarPorVinculoId(vinculoId).stream()
                .map(AfastamentoMapper::toResponse)
                .toList();
    }
}
