package br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.BuscarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.domain.mapper.JornadaMapper;
import org.springframework.stereotype.Component;

@Component
public class BuscarJornadaUseCase implements BuscarJornadaInputPort {

    private final JornadaPersistenceOutputPort jornadaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarJornadaUseCase(
            final JornadaPersistenceOutputPort jornadaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.jornadaPersistenceOutputPort = jornadaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoJornada buscarPorId(String id) {

        logger.info(getClass(), "Buscando jornada por ID: " + id);

        return jornadaPersistenceOutputPort.buscarPorId(id)
                .map(JornadaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Jornada não encontrada: " + id);
                    return new EntidadeNotFoundException("Jornada não encontrada: " + id);
                });
    }

    @Override
    public RetornoJornada buscarPorDescricao(String descricao) {

        logger.info(getClass(), "Buscando jornada por descrição");

        return jornadaPersistenceOutputPort.buscarPorDescricao(descricao)
                .map(JornadaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Jornada não encontrada para a descrição informada");
                    return new EntidadeNotFoundException(
                            "Jornada não encontrada com a descrição: " + descricao
                    );
                });
    }
}
