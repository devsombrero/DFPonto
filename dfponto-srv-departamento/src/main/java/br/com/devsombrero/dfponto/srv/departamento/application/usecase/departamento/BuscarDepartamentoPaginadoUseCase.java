package br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.BuscarDepartamentoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.mapper.DepartamentoMapper;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarDepartamentoPaginadoUseCase implements BuscarDepartamentoPaginadoInputPort {

    private final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarDepartamentoPaginadoUseCase(
            final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.departamentoPersistenceOutputPort = departamentoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoDepartamento> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusDepartamento status) {

        logger.info(getClass(), "Iniciando busca paginada de departamentos");

        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");

            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }

        Paginado<Departamento> pagina = status == null
                ? departamentoPersistenceOutputPort.buscarPaginado(tamanhoPagina, paginaAtual)
                : departamentoPersistenceOutputPort.buscarPaginadoPorStatus(status, tamanhoPagina, paginaAtual);

        logger.info(getClass(), "Busca paginada de departamentos realizada com sucesso");

        return pagina.map(DepartamentoMapper::toResponse);
    }
}
