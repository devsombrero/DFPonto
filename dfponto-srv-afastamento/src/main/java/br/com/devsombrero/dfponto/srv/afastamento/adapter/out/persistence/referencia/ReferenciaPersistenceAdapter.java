package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.referencia;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReferenciaPersistenceAdapter implements ReferenciaPersistenceOutputPort {

    private final ReferenciaMongoRepository repository;

    @Override
    public Optional<Referencia> buscar(TipoReferencia tipo, String id) {
        return repository.findById(ReferenciaDocument.chave(tipo, id)).map(ReferenciaDocument::toDomain);
    }

    @Override
    public void salvar(Referencia referencia) {
        repository.save(ReferenciaDocument.fromDomain(referencia));
    }

    @Override
    public void remover(TipoReferencia tipo, String id) {
        repository.deleteById(ReferenciaDocument.chave(tipo, id));
    }
}
