package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.RemoverLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.TipoEventoBancoHoras;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper.LancamentoMapper;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import org.springframework.stereotype.Component;

@Component
public class RemoverLancamentoUseCase implements RemoverLancamentoInputPort {

    private final LancamentoPersistenceOutputPort persistence;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public RemoverLancamentoUseCase(
            final LancamentoPersistenceOutputPort persistence,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.persistence = persistence;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void remover(String id) {
        logger.info(getClass(), "Iniciando remoção do lançamento " + id);
        Lancamento lancamento = persistence.buscarPorId(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Lançamento não encontrado: " + id));
        if (lancamento.automatico()) {
            throw new EntidadeUnprocessableException(
                    "Lançamentos automáticos só mudam pelo reprocessamento da apuração");
        }
        persistence.remover(id);
        eventoOutputPort.publicar(Evento.de(
                TipoEventoBancoHoras.LANCAMENTO_REMOVIDO, id, LancamentoMapper.toResponse(lancamento)));
        logger.info(getClass(), "Lançamento removido com sucesso: " + id);
    }
}
