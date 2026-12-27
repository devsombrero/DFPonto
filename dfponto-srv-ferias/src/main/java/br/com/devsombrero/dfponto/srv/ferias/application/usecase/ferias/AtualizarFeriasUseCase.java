package br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.AtualizarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.mapper.FeriasMapper;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AtualizarFeriasUseCase implements AtualizarFeriasInputPort {

    private final FeriasPersistenceOutputPort feriasPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final FeriasValidator feriasValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarFeriasUseCase(
            final FeriasPersistenceOutputPort feriasPersistenceOutputPort,
            final ReferenciaValidator referenciaValidator,
            final FeriasValidator feriasValidator,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.feriasPersistenceOutputPort = feriasPersistenceOutputPort;
        this.referenciaValidator = referenciaValidator;
        this.feriasValidator = feriasValidator;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoFerias atualizar(String id, Ferias alteracao) {
        logger.info(getClass(), "Iniciando atualização das férias: " + id);
        if (alteracao == null) {
            logger.warn(getClass(), "Atualização de férias recusada: requisição nula");
            throw new RequisicaoInvalidaException("Férias não podem ser nulas");
        }
        Ferias atual = feriasPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Atualização recusada: férias não encontradas: " + id);
                    return new EntidadeNotFoundException("Férias não encontradas: " + id);
                });
        if (!atual.programada()) {
            throw new EntidadeUnprocessableException("Férias canceladas não podem ser alteradas");
        }
        if (alteracao.vinculoId() != null && !alteracao.vinculoId().equals(atual.vinculoId())) {
            throw new EntidadeUnprocessableException("O vínculo das férias não pode ser alterado");
        }
        Ferias ferias = atual.mesclar(alteracao);
        ferias.validarPeriodo();
        if (!apenasReduz(atual, ferias)) {
            referenciaValidator.validarAtiva(TipoReferencia.VINCULO, ferias.vinculoId());
        }
        feriasValidator.validar(ferias);
        RetornoFerias retorno = FeriasMapper.toResponse(
                feriasPersistenceOutputPort.atualizar(id, ferias));
        eventoOutputPort.publicar(Evento.de(TipoEventoFerias.FERIAS_ALTERADAS, id, retorno));
        logger.info(getClass(), "Férias alteradas com sucesso: " + id);
        return retorno;
    }

    private static boolean apenasReduz(Ferias atual, Ferias ferias) {
        return ferias.periodoAquisitivoInicio().equals(atual.periodoAquisitivoInicio())
                && ferias.dataInicio().equals(atual.dataInicio())
                && Objects.equals(ferias.observacao(), atual.observacao())
                && ferias.dias() <= atual.dias()
                && ferias.diasAbono() <= atual.diasAbono()
                && ferias.diasConsumidos() < atual.diasConsumidos();
    }
}
