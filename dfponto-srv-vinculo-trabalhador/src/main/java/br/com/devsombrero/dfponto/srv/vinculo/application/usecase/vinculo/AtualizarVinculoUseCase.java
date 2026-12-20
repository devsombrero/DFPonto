package br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.AtualizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import org.springframework.stereotype.Component;

@Component
public class AtualizarVinculoUseCase implements AtualizarVinculoInputPort {

    private final VinculoPersistenceOutputPort vinculoPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarVinculoUseCase(
            final VinculoPersistenceOutputPort vinculoPersistenceOutputPort,
            final ReferenciaValidator referenciaValidator,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.vinculoPersistenceOutputPort = vinculoPersistenceOutputPort;
        this.referenciaValidator = referenciaValidator;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoVinculo atualizar(String id, Vinculo alteracao) {
        logger.info(getClass(), "Iniciando atualização do vínculo: " + id);
        if (alteracao == null) {
            logger.warn(getClass(), "Atualização de vínculo recusada: requisição nula");
            throw new RequisicaoInvalidaException("Vínculo não pode ser nulo");
        }
        Vinculo atual = vinculoPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Atualização recusada: vínculo não encontrado: " + id);
                    return new EntidadeNotFoundException("Vínculo não encontrado: " + id);
                });
        if (atual.status() == StatusVinculo.DESLIGADO) {
            logger.warn(getClass(), "Atualização recusada: vínculo desligado: " + id);
            throw new EntidadeUnprocessableException("Vínculo desligado não pode ser alterado");
        }
        if (alteracao.status() == StatusVinculo.DESLIGADO) {
            throw new EntidadeUnprocessableException(
                    "Para desligar o vínculo use PATCH /api/v1/vinculos/{id}/desligamento"
            );
        }
        Vinculo novo = atual.mesclar(alteracao);
        novo.validarContrato();
        if (!novo.cargoId().equals(atual.cargoId())) {
            referenciaValidator.validarAtiva(TipoReferencia.CARGO, novo.cargoId());
        }
        if (!novo.departamentoId().equals(atual.departamentoId())) {
            referenciaValidator.validarAtiva(TipoReferencia.DEPARTAMENTO, novo.departamentoId());
        }
        if (!novo.matricula().equals(atual.matricula())
                && vinculoPersistenceOutputPort.existeMatricula(novo.empresaId(), novo.matricula(), id)) {
            throw new EntidadeUnprocessableException(
                    "Já existe um vínculo com a matrícula " + novo.matricula() + " nesta empresa"
            );
        }
        if (novo.status() == StatusVinculo.ATIVO && atual.status() != StatusVinculo.ATIVO
                && vinculoPersistenceOutputPort.existeVinculoAtivo(novo.trabalhadorId(), novo.empresaId(), id)) {
            throw new EntidadeUnprocessableException(
                    "O trabalhador já possui um vínculo ATIVO nesta empresa"
            );
        }
        RetornoVinculo retorno = VinculoMapper.toResponse(vinculoPersistenceOutputPort.atualizar(id, novo));
        eventoOutputPort.publicar(Evento.de(TipoEventoVinculo.VINCULO_ATUALIZADO, id, retorno));
        logger.info(getClass(), "Vínculo atualizado com sucesso: " + id);
        return retorno;
    }
}
