package br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.AtualizarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.TipoEventoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.mapper.DepartamentoMapper;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import org.springframework.stereotype.Component;

@Component
public class AtualizarDepartamentoUseCase implements AtualizarDepartamentoInputPort {

    private final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarDepartamentoUseCase(
            final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.departamentoPersistenceOutputPort = departamentoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoDepartamento atualizar(String id, Departamento departamento) {

        logger.info(getClass(), "Iniciando atualização do departamento: " + id);

        if (departamento == null) {
            logger.warn(getClass(), "Atualização de departamento recusada: requisição nula");

            throw new RequisicaoInvalidaException("Departamento não pode ser nulo");
        }

        if (departamentoPersistenceOutputPort.buscarPorId(id).isEmpty()) {
            logger.warn(getClass(), "Atualização recusada: departamento não encontrado: " + id);

            throw new EntidadeNotFoundException("Departamento não encontrado: " + id);
        }

        if (departamento.codigo() != null && !departamento.codigo().isBlank()
                && departamentoPersistenceOutputPort.existePorCodigoEIdDiferente(departamento.codigo(), id)) {
            logger.warn(getClass(), "Atualização recusada: código pertence a outro departamento");

            throw new EntidadeUnprocessableException(
                    "Já existe outro departamento cadastrado com o código: " + departamento.codigo()
            );
        }

        RetornoDepartamento retorno = DepartamentoMapper.toResponse(
                departamentoPersistenceOutputPort.atualizar(id, departamento)
        );

        eventoOutputPort.publicar(
                Evento.de(TipoEventoDepartamento.DEPARTAMENTO_ATUALIZADO, retorno.id(), retorno)
        );

        logger.info(getClass(), "Departamento atualizado com sucesso: " + id);

        return retorno;
    }
}
