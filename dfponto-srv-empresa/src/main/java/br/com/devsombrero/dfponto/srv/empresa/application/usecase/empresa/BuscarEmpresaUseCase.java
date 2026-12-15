package br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.BuscarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.mapper.EmpresaMapper;
import org.springframework.stereotype.Component;

@Component
public class BuscarEmpresaUseCase implements BuscarEmpresaInputPort {

    private final EmpresaPersistenceOutputPort empresaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarEmpresaUseCase(
            final EmpresaPersistenceOutputPort empresaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.empresaPersistenceOutputPort = empresaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoEmpresa buscarPorId(String id) {

        logger.info(getClass(), "Buscando empresa por ID: " + id);

        return empresaPersistenceOutputPort.buscarPorId(id)
                .map(EmpresaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Empresa não encontrada: " + id);
                    return new EntidadeNotFoundException("Empresa não encontrada: " + id);
                });
    }

    @Override
    public RetornoEmpresa buscarPorCnpj(String cnpj) {

        logger.info(getClass(), "Buscando empresa por CNPJ");

        return empresaPersistenceOutputPort.buscarPorCnpj(cnpj)
                .map(EmpresaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Empresa não encontrada para o CNPJ informado");
                    return new EntidadeNotFoundException(
                            "Empresa não encontrada com o CNPJ: " + cnpj
                    );
                });
    }
}
