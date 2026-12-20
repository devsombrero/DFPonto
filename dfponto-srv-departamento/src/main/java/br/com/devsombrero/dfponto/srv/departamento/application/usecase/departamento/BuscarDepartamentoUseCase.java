package br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.BuscarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.mapper.DepartamentoMapper;
import org.springframework.stereotype.Component;

@Component
public class BuscarDepartamentoUseCase implements BuscarDepartamentoInputPort {

    private final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarDepartamentoUseCase(
            final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.departamentoPersistenceOutputPort = departamentoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoDepartamento buscarPorId(String id) {

        logger.info(getClass(), "Buscando departamento por ID: " + id);

        return departamentoPersistenceOutputPort.buscarPorId(id)
                .map(DepartamentoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Departamento não encontrado: " + id);
                    return new EntidadeNotFoundException("Departamento não encontrado: " + id);
                });
    }

    @Override
    public RetornoDepartamento buscarPorCodigo(String codigo) {

        logger.info(getClass(), "Buscando departamento por código: " + codigo);

        return departamentoPersistenceOutputPort.buscarPorCodigo(codigo)
                .map(DepartamentoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Departamento não encontrado com o código: " + codigo);
                    return new EntidadeNotFoundException("Departamento não encontrado com o código: " + codigo);
                });
    }
}
