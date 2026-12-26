package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.BuscarAfastamentoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.mapper.AfastamentoMapper;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import org.springframework.stereotype.Component;

@Component
public class BuscarAfastamentoPaginadoUseCase implements BuscarAfastamentoPaginadoInputPort {

    private final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarAfastamentoPaginadoUseCase(
            final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.afastamentoPersistenceOutputPort = afastamentoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public Paginado<RetornoAfastamento> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        logger.info(getClass(), "Iniciando busca paginada de afastamentos");
        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Parâmetros inválidos para busca paginada");
            throw new RequisicaoInvalidaException(
                    "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
            );
        }
        return afastamentoPersistenceOutputPort.buscarPaginado(tamanhoPagina, paginaAtual)
                .map(AfastamentoMapper::toResponse);
    }
}
