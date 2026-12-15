package br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.BuscarEmpresaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.empresa.domain.mapper.EmpresaMapper;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarEmpresaPaginadoUseCase implements BuscarEmpresaPaginadoInputPort {

    private final EmpresaPersistenceOutputPort empresaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarEmpresaPaginadoUseCase(
            final EmpresaPersistenceOutputPort empresaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.empresaPersistenceOutputPort = empresaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoEmpresa> buscarPaginado(int tamanhoPagina, int paginaAtual) {

        logger.info(getClass(), "Iniciando busca paginada de empresas");

        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");

            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }

        Paginado<RetornoEmpresa> resultado = empresaPersistenceOutputPort
                .buscarPaginado(tamanhoPagina, paginaAtual)
                .map(EmpresaMapper::toResponse);

        logger.info(getClass(), "Busca paginada de empresas realizada com sucesso");

        return resultado;
    }
}
