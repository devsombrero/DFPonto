package br.com.devsombrero.dfponto.srv.escala.application.usecase.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.BuscarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.mapper.EscalaMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class BuscarEscalaUseCase implements BuscarEscalaInputPort {

    private final EscalaPersistenceOutputPort escalaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarEscalaUseCase(
            final EscalaPersistenceOutputPort escalaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.escalaPersistenceOutputPort = escalaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoEscala buscarPorId(String id) {
        logger.info(getClass(), "Buscando escala por ID: " + id);
        return escalaPersistenceOutputPort.buscarPorId(id)
                .map(EscalaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Escala não encontrada: " + id);
                    return new EntidadeNotFoundException("Escala não encontrada: " + id);
                });
    }

    @Override
    public List<RetornoEscala> buscarPorVinculoId(String vinculoId) {
        logger.info(getClass(), "Buscando escalas do vínculo: " + vinculoId);
        return escalaPersistenceOutputPort.buscarPorVinculoId(vinculoId).stream()
                .map(EscalaMapper::toResponse)
                .toList();
    }

    @Override
    public RetornoEscala buscarVigente(String vinculoId, LocalDate data) {
        LocalDate referencia = data == null ? LocalDate.now() : data;
        logger.info(getClass(), "Buscando escala vigente do vínculo " + vinculoId + " em " + referencia);
        return escalaPersistenceOutputPort.buscarPorVinculoId(vinculoId).stream()
                .filter(escala -> escala.vigenteEm(referencia))
                .findFirst()
                .map(EscalaMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException(
                        "Nenhuma escala vigente para o vínculo " + vinculoId + " em " + referencia));
    }
}
