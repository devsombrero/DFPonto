package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.CadastrarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.TipoEventoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.mapper.AfastamentoMapper;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import org.springframework.stereotype.Component;

@Component
public class CadastrarAfastamentoUseCase implements CadastrarAfastamentoInputPort {

    private final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final SobreposicaoAfastamentoValidator sobreposicaoAfastamentoValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarAfastamentoUseCase(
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
    public RetornoAfastamento cadastrar(Afastamento afastamento) {
        logger.info(getClass(), "Iniciando cadastro de afastamento");
        if (afastamento == null) {
            logger.warn(getClass(), "Cadastro de afastamento recusado: requisição nula");
            throw new RequisicaoInvalidaException("Afastamento não pode ser nulo");
        }
        afastamento.validarPeriodo();
        referenciaValidator.validarAtiva(TipoReferencia.VINCULO, afastamento.vinculoId());
        sobreposicaoAfastamentoValidator.validar(afastamento);
        RetornoAfastamento retorno = AfastamentoMapper.toResponse(afastamentoPersistenceOutputPort.salvar(afastamento));
        eventoOutputPort.publicar(Evento.de(TipoEventoAfastamento.AFASTAMENTO_REGISTRADO, retorno.id(), retorno));
        logger.info(getClass(), "Afastamento cadastrado com sucesso: " + retorno.id());
        return retorno;
    }
}
