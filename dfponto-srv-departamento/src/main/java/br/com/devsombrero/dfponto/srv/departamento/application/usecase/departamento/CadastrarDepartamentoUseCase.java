package br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.CadastrarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.TipoEventoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.mapper.DepartamentoMapper;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import org.springframework.stereotype.Component;

@Component
public class CadastrarDepartamentoUseCase implements CadastrarDepartamentoInputPort {

    private final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarDepartamentoUseCase(
            final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.departamentoPersistenceOutputPort = departamentoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoDepartamento cadastrar(Departamento departamento) {

        logger.info(getClass(), "Iniciando cadastro de departamento");

        if (departamento == null) {
            logger.warn(getClass(), "Cadastro de departamento recusado: requisição nula");

            throw new RequisicaoInvalidaException("Departamento não pode ser nulo");
        }

        if (departamentoPersistenceOutputPort.existePorCodigo(departamento.codigo())) {
            logger.warn(getClass(), "Cadastro de departamento recusado: código já cadastrado");

            throw new EntidadeUnprocessableException(
                    "Já existe um departamento cadastrado com o código: " + departamento.codigo()
            );
        }

        Departamento departamentoSalvo = departamentoPersistenceOutputPort.salvar(departamento.comStatus(StatusDepartamento.ATIVO));

        RetornoDepartamento retorno = DepartamentoMapper.toResponse(departamentoSalvo);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoDepartamento.DEPARTAMENTO_CRIADO, retorno.id(), retorno)
        );

        logger.info(getClass(), "Departamento cadastrado com sucesso");

        return retorno;
    }
}
