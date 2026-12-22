package br.com.devsombrero.dfponto.srv.jornada.application.usecase.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.CadastrarJornadaInputPort;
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
public class CadastrarJornadaUseCase implements CadastrarJornadaInputPort {

    private final JornadaPersistenceOutputPort jornadaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarJornadaUseCase(
            final JornadaPersistenceOutputPort jornadaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.jornadaPersistenceOutputPort = jornadaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoJornada cadastrar(Jornada jornada) {

        logger.info(getClass(), "Iniciando cadastro de jornada");

        if (jornada == null) {
            logger.warn(getClass(), "Cadastro de jornada recusado: requisição nula");

            throw new RequisicaoInvalidaException("Jornada não pode ser nula");
        }

        jornada.validar();

        if (jornadaPersistenceOutputPort.existePorDescricao(jornada.descricao(), null)) {
            logger.warn(getClass(), "Cadastro de jornada recusado: descrição já cadastrada");

            throw new EntidadeUnprocessableException(
                    "Já existe uma jornada cadastrada com a descrição: " + jornada.descricao()
            );
        }

        RetornoJornada retorno = JornadaMapper.toResponse(jornadaPersistenceOutputPort.salvar(jornada));

        eventoOutputPort.publicar(
                Evento.de(TipoEventoJornada.JORNADA_CRIADA, retorno.id(), retorno)
        );

        logger.info(getClass(), "Jornada cadastrada com sucesso");

        return retorno;
    }
}
