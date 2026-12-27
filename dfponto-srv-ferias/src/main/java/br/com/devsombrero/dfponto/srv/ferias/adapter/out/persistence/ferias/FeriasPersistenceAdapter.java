package br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FeriasPersistenceAdapter implements FeriasPersistenceOutputPort {

    private final FeriasMongoRepository repository;

    @Override
    public Paginado<Ferias> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        Page<FeriasDocument> page = repository.findAll(
                PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("dataInicio").descending().and(Sort.by("id")))
        );
        return new Paginado<>(
                page.getContent().stream().map(FeriasDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public Optional<Ferias> buscarPorId(String id) {
        return repository.findById(id).map(FeriasDocument::toDomain);
    }

    @Override
    public List<Ferias> buscarPorVinculoId(String vinculoId) {
        return repository.findByVinculoIdOrderByDataInicioDesc(vinculoId).stream()
                .map(FeriasDocument::toDomain)
                .toList();
    }

    @Override
    public Ferias salvar(Ferias ferias) {
        return FeriasDocument.toDomain(repository.save(FeriasDocument.fromDomain(ferias)));
    }

    @Override
    public Ferias atualizar(String id, Ferias ferias) {
        FeriasDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Férias não encontradas: " + id));
        return FeriasDocument.toDomain(repository.save(document.atualizar(ferias)));
    }
}
