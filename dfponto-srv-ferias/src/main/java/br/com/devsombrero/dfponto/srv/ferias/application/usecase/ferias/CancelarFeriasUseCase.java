package br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.CancelarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.mapper.FeriasMapper;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import org.springframework.stereotype.Component;

@Component
public class CancelarFeriasUseCase implements CancelarFeriasInputPort {

    private final FeriasPersistenceOutputPort feriasPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CancelarFeriasUseCase(
            final FeriasPersistenceOutputPort feriasPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.feriasPersistenceOutputPort = feriasPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoFerias cancelar(String id, String motivo) {
        logger.info(getClass(), "Iniciando cancelamento das férias: " + id);
        if (motivo == null || motivo.isBlank()) {
            throw new RequisicaoInvalidaException("Motivo do cancelamento é obrigatório");
        }
        Ferias atual = feriasPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Cancelamento recusado: férias não encontradas: " + id);
                    return new EntidadeNotFoundException("Férias não encontradas: " + id);
                });
        if (!atual.programada()) {
            throw new EntidadeUnprocessableException("Férias já estão canceladas");
        }
        RetornoFerias retorno = FeriasMapper.toResponse(
                feriasPersistenceOutputPort.atualizar(id, atual.cancelar(motivo)));
        eventoOutputPort.publicar(Evento.de(TipoEventoFerias.FERIAS_CANCELADAS, id, retorno));
        logger.info(getClass(), "Férias canceladas com sucesso: " + id);
        return retorno;
    }
}
