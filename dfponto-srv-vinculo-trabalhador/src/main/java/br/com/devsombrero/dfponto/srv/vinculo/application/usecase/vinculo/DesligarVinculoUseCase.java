package br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.DesligarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DesligarVinculoUseCase implements DesligarVinculoInputPort {

    private final VinculoPersistenceOutputPort vinculoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public DesligarVinculoUseCase(
            final VinculoPersistenceOutputPort vinculoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.vinculoPersistenceOutputPort = vinculoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoVinculo desligar(String id, LocalDate dataDemissao, String motivoDesligamento) {
        logger.info(getClass(), "Iniciando desligamento do vínculo: " + id);
        Vinculo atual = vinculoPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Desligamento recusado: vínculo não encontrado: " + id);
                    return new EntidadeNotFoundException("Vínculo não encontrado: " + id);
                });
        if (atual.status() == StatusVinculo.DESLIGADO) {
            logger.warn(getClass(), "Desligamento recusado: vínculo já desligado: " + id);
            throw new EntidadeUnprocessableException("O vínculo já está desligado");
        }
        if (dataDemissao.isBefore(atual.dataAdmissao())) {
            logger.warn(getClass(), "Desligamento recusado: demissão anterior à admissão: " + id);
            throw new EntidadeUnprocessableException(
                    "A data de demissão não pode ser anterior à data de admissão"
            );
        }
        RetornoVinculo retorno = VinculoMapper.toResponse(
                vinculoPersistenceOutputPort.atualizar(id, atual.desligar(dataDemissao, motivoDesligamento))
        );
        eventoOutputPort.publicar(Evento.de(TipoEventoVinculo.VINCULO_DESLIGADO, id, retorno));
        logger.info(getClass(), "Vínculo desligado com sucesso: " + id);
        return retorno;
    }
}
