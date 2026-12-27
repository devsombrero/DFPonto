package br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.BuscarFeriasPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.mapper.FeriasMapper;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarFeriasPaginadoUseCase implements BuscarFeriasPaginadoInputPort {

    private final FeriasPersistenceOutputPort feriasPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarFeriasPaginadoUseCase(
            final FeriasPersistenceOutputPort feriasPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.feriasPersistenceOutputPort = feriasPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoFerias> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        logger.info(getClass(), "Iniciando busca paginada de férias");
        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");
            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }
        return feriasPersistenceOutputPort.buscarPaginado(tamanhoPagina, paginaAtual)
                .map(FeriasMapper::toResponse);
    }
}
