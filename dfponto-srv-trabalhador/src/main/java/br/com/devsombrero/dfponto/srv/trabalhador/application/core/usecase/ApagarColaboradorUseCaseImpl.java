package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.TipoEventoTrabalhador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper.RetornoColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.ApagarColaboradorUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.LoggerOutputPort;

public class ApagarColaboradorUseCaseImpl implements ApagarColaboradorUseCase {

    private final ColaboradorGateway colaboradorGateway;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarColaboradorUseCaseImpl(
            final ColaboradorGateway colaboradorGateway,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.colaboradorGateway = colaboradorGateway;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(final String id) {
        logger.info(getClass(), "Iniciando exclusão do colaborador: " + id);

        RetornoColaborador colaborador = colaboradorGateway.buscarPorId(id)
                .map(RetornoColaboradorMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException("Colaborador não encontrado: " + id));

        colaboradorGateway.removerPorId(id);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoTrabalhador.TRABALHADOR_REMOVIDO, colaborador.id(), colaborador)
        );

        logger.info(getClass(), "Colaborador excluído: " + id);
    }
}
