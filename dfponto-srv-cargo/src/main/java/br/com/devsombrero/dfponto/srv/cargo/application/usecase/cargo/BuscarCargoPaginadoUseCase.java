package br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.BuscarCargoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.cargo.domain.mapper.CargoMapper;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarCargoPaginadoUseCase implements BuscarCargoPaginadoInputPort {

    private final CargoPersistenceOutputPort cargoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarCargoPaginadoUseCase(
            final CargoPersistenceOutputPort cargoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.cargoPersistenceOutputPort = cargoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoCargo> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusCargo status) {

        logger.info(getClass(), "Iniciando busca paginada de cargos");

        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");

            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }

        Paginado<Cargo> pagina = status == null
                ? cargoPersistenceOutputPort.buscarPaginado(tamanhoPagina, paginaAtual)
                : cargoPersistenceOutputPort.buscarPaginadoPorStatus(status, tamanhoPagina, paginaAtual);

        logger.info(getClass(), "Busca paginada de cargos realizada com sucesso");

        return pagina.map(CargoMapper::toResponse);
    }
}
