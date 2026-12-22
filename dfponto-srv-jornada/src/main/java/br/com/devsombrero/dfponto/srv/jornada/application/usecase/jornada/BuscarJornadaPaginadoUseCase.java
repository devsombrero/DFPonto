package br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.BuscarJornadaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.jornada.domain.mapper.JornadaMapper;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarJornadaPaginadoUseCase implements BuscarJornadaPaginadoInputPort {

    private final JornadaPersistenceOutputPort jornadaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarJornadaPaginadoUseCase(
            final JornadaPersistenceOutputPort jornadaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.jornadaPersistenceOutputPort = jornadaPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoJornada> buscarPaginado(int tamanhoPagina, int paginaAtual) {

        logger.info(getClass(), "Iniciando busca paginada de jornadas");

        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");

            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }

        Paginado<RetornoJornada> resultado = jornadaPersistenceOutputPort
                .buscarPaginado(tamanhoPagina, paginaAtual)
                .map(JornadaMapper::toResponse);

        logger.info(getClass(), "Busca paginada de jornadas realizada com sucesso");

        return resultado;
    }
}
