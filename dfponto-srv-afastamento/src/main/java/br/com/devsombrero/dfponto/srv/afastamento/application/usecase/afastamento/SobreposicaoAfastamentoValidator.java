package br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SobreposicaoAfastamentoValidator {

    private final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort;

    public SobreposicaoAfastamentoValidator(final AfastamentoPersistenceOutputPort afastamentoPersistenceOutputPort) {
        this.afastamentoPersistenceOutputPort = afastamentoPersistenceOutputPort;
    }

    public void validar(Afastamento afastamento) {
        boolean sobrepoe = afastamentoPersistenceOutputPort.buscarPorVinculoId(afastamento.vinculoId()).stream()
                .filter(Afastamento::ativo)
                .filter(outro -> !Objects.equals(outro.id(), afastamento.id()))
                .anyMatch(afastamento::sobrepoe);
        if (sobrepoe) {
            throw new EntidadeUnprocessableException("O período informado se sobrepõe a outro afastamento ativo do vínculo");
        }
    }
}
