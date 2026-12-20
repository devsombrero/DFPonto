package br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.CadastrarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import org.springframework.stereotype.Component;

@Component
public class CadastrarVinculoUseCase implements CadastrarVinculoInputPort {

    private final VinculoPersistenceOutputPort vinculoPersistenceOutputPort;
    private final ReferenciaValidator referenciaValidator;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarVinculoUseCase(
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
    public RetornoVinculo cadastrar(Vinculo vinculo) {
        logger.info(getClass(), "Iniciando cadastro de vínculo");
        if (vinculo == null) {
            logger.warn(getClass(), "Cadastro de vínculo recusado: requisição nula");
            throw new RequisicaoInvalidaException("Vínculo não pode ser nulo");
        }
        vinculo.validarContrato();
        referenciaValidator.validarAtiva(TipoReferencia.TRABALHADOR, vinculo.trabalhadorId());
        referenciaValidator.validarAtiva(TipoReferencia.EMPRESA, vinculo.empresaId());
        referenciaValidator.validarAtiva(TipoReferencia.CARGO, vinculo.cargoId());
        referenciaValidator.validarAtiva(TipoReferencia.DEPARTAMENTO, vinculo.departamentoId());
        if (vinculoPersistenceOutputPort.existeMatricula(vinculo.empresaId(), vinculo.matricula(), null)) {
            logger.warn(getClass(), "Cadastro de vínculo recusado: matrícula já usada na empresa");
            throw new EntidadeUnprocessableException(
                    "Já existe um vínculo com a matrícula " + vinculo.matricula() + " nesta empresa"
            );
        }
        if (vinculoPersistenceOutputPort.existeVinculoAtivo(vinculo.trabalhadorId(), vinculo.empresaId(), null)) {
            logger.warn(getClass(), "Cadastro de vínculo recusado: trabalhador já possui vínculo ativo");
            throw new EntidadeUnprocessableException(
                    "O trabalhador já possui um vínculo ATIVO nesta empresa"
            );
        }
        RetornoVinculo retorno = VinculoMapper.toResponse(
                vinculoPersistenceOutputPort.salvar(vinculo.comStatus(StatusVinculo.ATIVO))
        );
        eventoOutputPort.publicar(Evento.de(TipoEventoVinculo.VINCULO_CRIADO, retorno.id(), retorno));
        logger.info(getClass(), "Vínculo cadastrado com sucesso: " + retorno.id());
        return retorno;
    }
}
