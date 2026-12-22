package br.com.devsombrero.dfponto.srv.escala.application.usecase.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.BuscarEscalaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.escala.domain.mapper.EscalaMapper;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarEscalaPaginadoUseCase implements BuscarEscalaPaginadoInputPort {

    private final EscalaPersistenceOutputPort escalaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarEscalaPaginadoUseCase(
            final EscalaPersistenceOutputPort escalaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.escalaPersistenceOutputPort = escalaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoEscala> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        logger.info(getClass(), "Iniciando busca paginada de escalas");
        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");
            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }
        return escalaPersistenceOutputPort.buscarPaginado(tamanhoPagina, paginaAtual)
                .map(EscalaMapper::toResponse);
    }
}
