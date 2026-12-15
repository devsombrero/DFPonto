package br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.ApagarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.TipoEventoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.mapper.EmpresaMapper;
import org.springframework.stereotype.Component;

@Component
public class ApagarEmpresaUseCase implements ApagarEmpresaInputPort {

    private final EmpresaPersistenceOutputPort empresaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public ApagarEmpresaUseCase(
            final EmpresaPersistenceOutputPort empresaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.empresaPersistenceOutputPort = empresaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public void apagar(String id) {

        logger.info(getClass(), "Iniciando exclusão da empresa: " + id);

        RetornoEmpresa empresa = empresaPersistenceOutputPort.buscarPorId(id)
                .map(EmpresaMapper::toResponse)
                .orElseThrow(() -> {
                    logger.warn(getClass(), "Exclusão recusada: empresa não encontrada: " + id);
                    return new EntidadeNotFoundException("Empresa não encontrada: " + id);
                });

        empresaPersistenceOutputPort.deletar(id);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoEmpresa.EMPRESA_REMOVIDA, id, empresa)
        );

        logger.info(getClass(), "Empresa excluída com sucesso: " + id);
    }
}
