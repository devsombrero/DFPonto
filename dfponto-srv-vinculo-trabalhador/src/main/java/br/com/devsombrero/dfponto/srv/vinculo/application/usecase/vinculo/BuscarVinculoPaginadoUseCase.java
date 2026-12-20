package br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.BuscarVinculoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarVinculoPaginadoUseCase implements BuscarVinculoPaginadoInputPort {

    private final VinculoPersistenceOutputPort vinculoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarVinculoPaginadoUseCase(
            final VinculoPersistenceOutputPort vinculoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.vinculoPersistenceOutputPort = vinculoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoVinculo> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        logger.info(getClass(), "Iniciando busca paginada de vínculos");
        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");
            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }
        return vinculoPersistenceOutputPort.buscarPaginado(tamanhoPagina, paginaAtual)
                .map(VinculoMapper::toResponse);
    }
}
