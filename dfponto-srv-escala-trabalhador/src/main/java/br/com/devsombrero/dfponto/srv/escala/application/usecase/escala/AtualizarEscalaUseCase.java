package br.com.devsombrero.dfponto.srv.escala.application.usecase.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.AtualizarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.escala.domain.mapper.EscalaMapper;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import org.springframework.stereotype.Component;

@Component
public class AtualizarEscalaUseCase implements AtualizarEscalaInputPort {

    private final EscalaPersistenceOutputPort escalaPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final SobreposicaoEscalaValidator sobreposicaoEscalaValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarEscalaUseCase(
            final EscalaPersistenceOutputPort escalaPersistenceOutputPort,
            final ReferenciaValidator referenciaValidator,
            final SobreposicaoEscalaValidator sobreposicaoEscalaValidator,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.escalaPersistenceOutputPort = escalaPersistenceOutputPort;
        this.referenciaValidator = referenciaValidator;
        this.sobreposicaoEscalaValidator = sobreposicaoEscalaValidator;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoEscala atualizar(String id, Escala alteracao) {
        logger.info(getClass(), "Iniciando atualização da escala: " + id);
        if (alteracao == null) {
            logger.warn(getClass(), "Atualização de escala recusada: requisição nula");
            throw new RequisicaoInvalidaException("Escala não pode ser nula");
        }
        Escala atual = escalaPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Atualização recusada: escala não encontrada: " + id);
                    return new EntidadeNotFoundException("Escala não encontrada: " + id);
                });
        if (alteracao.vinculoId() != null && !alteracao.vinculoId().equals(atual.vinculoId())) {
            throw new EntidadeUnprocessableException("O vínculo da escala não pode ser alterado");
        }
        Escala escala = atual.mesclar(alteracao);
        escala.validarPeriodo();
        if (!apenasEncerra(atual, escala)) {
            referenciaValidator.validarAtiva(TipoReferencia.VINCULO, escala.vinculoId());
        }
        if (!escala.jornadaId().equals(atual.jornadaId())) {
            referenciaValidator.validarAtiva(TipoReferencia.JORNADA, escala.jornadaId());
        }
        sobreposicaoEscalaValidator.validar(escala);
        RetornoEscala retorno = EscalaMapper.toResponse(escalaPersistenceOutputPort.atualizar(id, escala));
        eventoOutputPort.publicar(Evento.de(TipoEventoEscala.ESCALA_ATUALIZADA, id, retorno));
        logger.info(getClass(), "Escala atualizada com sucesso: " + id);
        return retorno;
    }

    private static boolean apenasEncerra(Escala atual, Escala escala) {
        return escala.jornadaId().equals(atual.jornadaId())
                && escala.dataInicio().equals(atual.dataInicio())
                && escala.dataFim() != null
                && (atual.dataFim() == null || !escala.dataFim().isAfter(atual.dataFim()));
    }
}
