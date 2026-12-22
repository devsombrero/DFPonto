package br.com.devsombrero.dfponto.srv.escala.application.usecase.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.CadastrarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.escala.domain.mapper.EscalaMapper;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import org.springframework.stereotype.Component;

@Component
public class CadastrarEscalaUseCase implements CadastrarEscalaInputPort {

    private final EscalaPersistenceOutputPort escalaPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final SobreposicaoEscalaValidator sobreposicaoEscalaValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarEscalaUseCase(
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
    public RetornoEscala cadastrar(Escala escala) {
        logger.info(getClass(), "Iniciando cadastro de escala");
        if (escala == null) {
            logger.warn(getClass(), "Cadastro de escala recusado: requisição nula");
            throw new RequisicaoInvalidaException("Escala não pode ser nula");
        }
        escala.validarPeriodo();
        referenciaValidator.validarAtiva(TipoReferencia.VINCULO, escala.vinculoId());
        referenciaValidator.validarAtiva(TipoReferencia.JORNADA, escala.jornadaId());
        sobreposicaoEscalaValidator.validar(escala);
        RetornoEscala retorno = EscalaMapper.toResponse(escalaPersistenceOutputPort.salvar(escala));
        eventoOutputPort.publicar(Evento.de(TipoEventoEscala.ESCALA_CRIADA, retorno.id(), retorno));
        logger.info(getClass(), "Escala cadastrada com sucesso: " + retorno.id());
        return retorno;
    }
}
