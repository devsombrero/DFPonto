package br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DepartamentoPersistenceAdapter implements DepartamentoPersistenceOutputPort {

    private final DepartamentoMongoRepository repository;

    @Override
    public Paginado<Departamento> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return paginar(repository.findAll(PageRequest.of(paginaAtual, tamanhoPagina)));
    }

    @Override
    public Paginado<Departamento> buscarPaginadoPorStatus(StatusDepartamento status, int tamanhoPagina, int paginaAtual) {
        return paginar(repository.findByStatus(status, PageRequest.of(paginaAtual, tamanhoPagina)));
    }

    @Override
    public Optional<Departamento> buscarPorId(String id) {
        return repository.findById(id).map(DepartamentoDocument::toDomain);
    }

    @Override
    public Optional<Departamento> buscarPorCodigo(String codigo) {
        return repository.findByCodigo(codigo).map(DepartamentoDocument::toDomain);
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return repository.existsByCodigo(codigo);
    }

    @Override
    public boolean existePorCodigoEIdDiferente(String codigo, String id) {
        return repository.existsByCodigoAndIdNot(codigo, id);
    }

    @Override
    public Departamento salvar(Departamento departamento) {
        return DepartamentoDocument.toDomain(repository.save(DepartamentoDocument.fromDomain(departamento)));
    }

    @Override
    public Departamento atualizar(String id, Departamento departamento) {
        DepartamentoDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Departamento não encontrado: " + id));

        return DepartamentoDocument.toDomain(repository.save(document.atualizar(departamento)));
    }

    @Override
    public void deletar(String id) {
        if (!repository.existsById(id)) {
            throw new EntidadeNotFoundException("Departamento não encontrado: " + id);
        }

        repository.deleteById(id);
    }

    private Paginado<Departamento> paginar(Page<DepartamentoDocument> page) {
        return new Paginado<>(
                page.getContent().stream().map(DepartamentoDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }
}
