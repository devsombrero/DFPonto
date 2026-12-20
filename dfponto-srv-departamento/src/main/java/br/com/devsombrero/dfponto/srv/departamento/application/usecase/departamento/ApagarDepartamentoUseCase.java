package br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.ApagarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.TipoEventoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.mapper.DepartamentoMapper;
import org.springframework.stereotype.Component;

@Component
public class ApagarDepartamentoUseCase implements ApagarDepartamentoInputPort {

    private final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarDepartamentoUseCase(
            final DepartamentoPersistenceOutputPort departamentoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.departamentoPersistenceOutputPort = departamentoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(String id) {

        logger.info(getClass(), "Iniciando exclusão do departamento: " + id);

        RetornoDepartamento departamento = departamentoPersistenceOutputPort.buscarPorId(id)
                .map(DepartamentoMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Exclusão recusada: departamento não encontrado: " + id);
                    return new EntidadeNotFoundException("Departamento não encontrado: " + id);
                });

        departamentoPersistenceOutputPort.deletar(id);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoDepartamento.DEPARTAMENTO_REMOVIDO, id, departamento)
        );

        logger.info(getClass(), "Departamento excluído com sucesso: " + id);
    }
}
