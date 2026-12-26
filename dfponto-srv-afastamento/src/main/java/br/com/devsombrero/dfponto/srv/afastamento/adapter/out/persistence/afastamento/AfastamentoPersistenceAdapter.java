package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AfastamentoPersistenceAdapter implements AfastamentoPersistenceOutputPort {

    private final AfastamentoMongoRepository repository;

    @Override
    public Paginado<Afastamento> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        Page<AfastamentoDocument> page = repository.findAll(
                PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("dataInicio").descending().and(Sort.by("id")))
        );
        return new Paginado<>(
                page.getContent().stream().map(AfastamentoDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public Optional<Afastamento> buscarPorId(String id) {
        return repository.findById(id).map(AfastamentoDocument::toDomain);
    }

    @Override
    public List<Afastamento> buscarPorVinculoId(String vinculoId) {
        return repository.findByVinculoIdOrderByDataInicioDesc(vinculoId).stream()
                .map(AfastamentoDocument::toDomain)
                .toList();
    }

    @Override
    public Afastamento salvar(Afastamento afastamento) {
        return AfastamentoDocument.toDomain(repository.save(AfastamentoDocument.fromDomain(afastamento)));
    }

    @Override
    public Afastamento atualizar(String id, Afastamento afastamento) {
        AfastamentoDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Afastamento não encontrado: " + id));
        return AfastamentoDocument.toDomain(repository.save(document.atualizar(afastamento)));
    }
}
