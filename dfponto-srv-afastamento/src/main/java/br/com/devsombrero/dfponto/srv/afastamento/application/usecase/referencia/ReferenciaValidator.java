package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import org.springframework.stereotype.Component;

@Component
public class ReferenciaValidator {

    private final ReferenciaPersistenceOutputPort referenciaPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public ReferenciaValidator(
            final ReferenciaPersistenceOutputPort referenciaPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.referenciaPersistenceOutputPort = referenciaPersistenceOutputPort;
        this.logger = logger;
    }

    public void validarAtiva(TipoReferencia tipo, String id) {
        boolean ativa = referenciaPersistenceOutputPort.buscar(tipo, id)
                .map(Referencia::ativa)
                .orElse(false);
        if (!ativa) {
            logger.warn(getClass(), "Referência indisponível: " + tipo + " " + id);
            throw new EntidadeUnprocessableException(tipo.mensagemIndisponivel(id));
        }
    }
}
