package br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EscalaPersistenceAdapter implements EscalaPersistenceOutputPort {

    private final EscalaMongoRepository repository;

    @Override
    public Paginado<Escala> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        Page<EscalaDocument> page = repository.findAll(
                PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("dataInicio").descending().and(Sort.by("id")))
        );
        return new Paginado<>(
                page.getContent().stream().map(EscalaDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public Optional<Escala> buscarPorId(String id) {
        return repository.findById(id).map(EscalaDocument::toDomain);
    }

    @Override
    public List<Escala> buscarPorVinculoId(String vinculoId) {
        return repository.findByVinculoIdOrderByDataInicioDesc(vinculoId).stream()
                .map(EscalaDocument::toDomain)
                .toList();
    }

    @Override
    public Escala salvar(Escala escala) {
        return EscalaDocument.toDomain(repository.save(EscalaDocument.fromDomain(escala)));
    }

    @Override
    public Escala atualizar(String id, Escala escala) {
        EscalaDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Escala não encontrada: " + id));
        return EscalaDocument.toDomain(repository.save(document.atualizar(escala)));
    }

    @Override
    public void deletar(String id) {
        if (!repository.existsById(id)) {
            throw new EntidadeNotFoundException("Escala não encontrada: " + id);
        }
        repository.deleteById(id);
    }
}
