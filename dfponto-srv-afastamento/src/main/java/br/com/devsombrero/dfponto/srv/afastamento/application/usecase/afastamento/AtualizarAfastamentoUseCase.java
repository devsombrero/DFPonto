package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.AtualizarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.TipoEventoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.mapper.AfastamentoMapper;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AtualizarAfastamentoUseCase implements AtualizarAfastamentoInputPort {

    private final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final SobreposicaoAfastamentoValidator sobreposicaoAfastamentoValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarAfastamentoUseCase(
            final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort,
            final ReferenciaValidator referenciaValidator,
            final SobreposicaoAfastamentoValidator sobreposicaoAfastamentoValidator,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.afastamentoPersistenceOutputPort = afastamentoPersistenceOutputPort;
        this.referenciaValidator = referenciaValidator;
        this.sobreposicaoAfastamentoValidator = sobreposicaoAfastamentoValidator;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoAfastamento atualizar(String id, Afastamento alteracao) {
        logger.info(getClass(), "Iniciando atualização do afastamento: " + id);
        if (alteracao == null) {
            logger.warn(getClass(), "Atualização de afastamento recusada: requisição nula");
            throw new RequisicaoInvalidaException("Afastamento não pode ser nulo");
        }
        Afastamento atual = afastamentoPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Atualização recusada: afastamento não encontrado: " + id);
                    return new EntidadeNotFoundException("Afastamento não encontrado: " + id);
                });
        if (!atual.ativo()) {
            throw new EntidadeUnprocessableException("Afastamento cancelado não pode ser alterado");
        }
        if (alteracao.vinculoId() != null && !alteracao.vinculoId().equals(atual.vinculoId())) {
            throw new EntidadeUnprocessableException("O vínculo do afastamento não pode ser alterado");
        }
        Afastamento afastamento = atual.mesclar(alteracao);
        afastamento.validarPeriodo();
        if (!apenasEncerra(atual, afastamento)) {
            referenciaValidator.validarAtiva(TipoReferencia.VINCULO, afastamento.vinculoId());
        }
        sobreposicaoAfastamentoValidator.validar(afastamento);
        RetornoAfastamento retorno = AfastamentoMapper.toResponse(
                afastamentoPersistenceOutputPort.atualizar(id, afastamento));
        eventoOutputPort.publicar(Evento.de(TipoEventoAfastamento.AFASTAMENTO_ATUALIZADO, id, retorno));
        logger.info(getClass(), "Afastamento atualizado com sucesso: " + id);
        return retorno;
    }

    private static boolean apenasEncerra(Afastamento atual, Afastamento afastamento) {
        return afastamento.tipo() == atual.tipo()
                && afastamento.dataInicio().equals(atual.dataInicio())
                && Objects.equals(afastamento.cid(), atual.cid())
                && Objects.equals(afastamento.observacao(), atual.observacao())
                && afastamento.dataFim() != null
                && (atual.dataFim() == null || afastamento.dataFim().isBefore(atual.dataFim()));
    }
}
