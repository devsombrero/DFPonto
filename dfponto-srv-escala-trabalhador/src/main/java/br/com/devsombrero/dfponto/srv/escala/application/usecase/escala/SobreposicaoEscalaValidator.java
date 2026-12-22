package br.com.devsombrero.dfponto.srv.escala.application.usecase.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SobreposicaoEscalaValidator {

    private final EscalaPersistenceOutputPort escalaPersistenceOutputPort;

    public SobreposicaoEscalaValidator(final EscalaPersistenceOutputPort escalaPersistenceOutputPort) {
        this.escalaPersistenceOutputPort = escalaPersistenceOutputPort;
    }

    public void validar(Escala escala) {
        boolean sobrepoe = escalaPersistenceOutputPort.buscarPorVinculoId(escala.vinculoId()).stream()
                .filter(outra -> !Objects.equals(outra.id(), escala.id()))
                .anyMatch(escala::sobrepoe);
        if (sobrepoe) {
            throw new EntidadeUnprocessableException("O período informado se sobrepõe a outra escala do vínculo");
        }
    }
}
