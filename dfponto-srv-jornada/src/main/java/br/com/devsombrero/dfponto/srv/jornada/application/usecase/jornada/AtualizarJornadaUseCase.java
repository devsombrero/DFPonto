package br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.AtualizarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.jornada.domain.event.TipoEventoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.jornada.domain.mapper.JornadaMapper;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import org.springframework.stereotype.Component;

@Component
public class AtualizarJornadaUseCase implements AtualizarJornadaInputPort {

    private final JornadaPersistenceOutputPort jornadaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarJornadaUseCase(
            final JornadaPersistenceOutputPort jornadaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.jornadaPersistenceOutputPort = jornadaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoJornada atualizar(String id, Jornada jornada) {

        logger.info(getClass(), "Iniciando atualização da jornada: " + id);

        if (jornada == null) {
            logger.warn(getClass(), "Atualização de jornada recusada: requisição nula");

            throw new RequisicaoInvalidaException("Jornada não pode ser nula");
        }

        Jornada atual = jornadaPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Atualização recusada: jornada não encontrada: " + id);
                    return new EntidadeNotFoundException("Jornada não encontrada: " + id);
                });

        Jornada mesclada = atual.mesclar(jornada);
        mesclada.validar();

        if (jornadaPersistenceOutputPort.existePorDescricao(mesclada.descricao(), id)) {
            logger.warn(getClass(), "Atualização recusada: descrição pertence a outra jornada");

            throw new EntidadeUnprocessableException(
                    "Já existe outra jornada cadastrada com a descrição: " + mesclada.descricao()
            );
        }

        RetornoJornada retorno = JornadaMapper.toResponse(
                jornadaPersistenceOutputPort.atualizar(id, mesclada)
        );

        eventoOutputPort.publicar(
                Evento.de(TipoEventoJornada.JORNADA_ATUALIZADA, retorno.id(), retorno)
        );

        logger.info(getClass(), "Jornada atualizada com sucesso: " + id);

        return retorno;
    }
}
