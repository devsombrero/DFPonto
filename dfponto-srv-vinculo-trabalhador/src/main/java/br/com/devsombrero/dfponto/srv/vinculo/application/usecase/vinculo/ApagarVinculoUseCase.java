package br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.ApagarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import org.springframework.stereotype.Component;

@Component
public class ApagarVinculoUseCase implements ApagarVinculoInputPort {

    private final VinculoPersistenceOutputPort vinculoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarVinculoUseCase(
            final VinculoPersistenceOutputPort vinculoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.vinculoPersistenceOutputPort = vinculoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(String id) {
        logger.info(getClass(), "Iniciando exclusão do vínculo: " + id);
        RetornoVinculo vinculo = vinculoPersistenceOutputPort.buscarPorId(id)
                .map(VinculoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Exclusão recusada: vínculo não encontrado: " + id);
                    return new EntidadeNotFoundException("Vínculo não encontrado: " + id);
                });
        vinculoPersistenceOutputPort.deletar(id);
        eventoOutputPort.publicar(Evento.de(TipoEventoVinculo.VINCULO_REMOVIDO, id, vinculo));
        logger.info(getClass(), "Vínculo excluído com sucesso: " + id);
    }
}
