package br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.CadastrarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.mapper.FeriasMapper;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import org.springframework.stereotype.Component;

@Component
public class CadastrarFeriasUseCase implements CadastrarFeriasInputPort {

    private final FeriasPersistenceOutputPort feriasPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final FeriasValidator feriasValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarFeriasUseCase(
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
    public RetornoFerias cadastrar(Ferias ferias) {
        logger.info(getClass(), "Iniciando cadastro de férias");
        if (ferias == null) {
            logger.warn(getClass(), "Cadastro de férias recusado: requisição nula");
            throw new RequisicaoInvalidaException("Férias não podem ser nulas");
        }
        ferias = ferias.comAbonoPadrao();
        ferias.validarPeriodo();
        referenciaValidator.validarAtiva(TipoReferencia.VINCULO, ferias.vinculoId());
        feriasValidator.validar(ferias);
        RetornoFerias retorno = FeriasMapper.toResponse(feriasPersistenceOutputPort.salvar(ferias));
        eventoOutputPort.publicar(Evento.de(TipoEventoFerias.FERIAS_PROGRAMADAS, retorno.id(), retorno));
        logger.info(getClass(), "Férias programadas com sucesso: " + retorno.id());
        return retorno;
    }
}
