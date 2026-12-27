package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.CancelarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.TipoEventoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.mapper.AfastamentoMapper;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import org.springframework.stereotype.Component;

@Component
public class CancelarAfastamentoUseCase implements CancelarAfastamentoInputPort {

    private final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CancelarAfastamentoUseCase(
            final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.afastamentoPersistenceOutputPort = afastamentoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoAfastamento cancelar(String id, String motivo) {
        logger.info(getClass(), "Iniciando cancelamento do afastamento: " + id);
        if (motivo == null || motivo.isBlank()) {
            throw new RequisicaoInvalidaException("Motivo do cancelamento é obrigatório");
        }
        Afastamento atual = afastamentoPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Cancelamento recusado: afastamento não encontrado: " + id);
                    return new EntidadeNotFoundException("Afastamento não encontrado: " + id);
                });
        if (!atual.ativo()) {
            throw new EntidadeUnprocessableException("Afastamento já está cancelado");
        }
        RetornoAfastamento retorno = AfastamentoMapper.toResponse(
                afastamentoPersistenceOutputPort.atualizar(id, atual.cancelar(motivo)));
        eventoOutputPort.publicar(Evento.de(TipoEventoAfastamento.AFASTAMENTO_CANCELADO, id, retorno));
        logger.info(getClass(), "Afastamento cancelado com sucesso: " + id);
        return retorno;
    }
}
