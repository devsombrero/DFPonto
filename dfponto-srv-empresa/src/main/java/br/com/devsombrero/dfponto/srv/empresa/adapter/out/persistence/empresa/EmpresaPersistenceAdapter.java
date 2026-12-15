package br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmpresaPersistenceAdapter implements EmpresaPersistenceOutputPort {

    private final EmpresaMongoRepository repository;

    @Override
    public Paginado<Empresa> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        Page<EmpresaDocument> page = repository.findAll(PageRequest.of(paginaAtual, tamanhoPagina));

        return new Paginado<>(
                page.getContent().stream().map(EmpresaDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public Optional<Empresa> buscarPorId(String id) {
        return repository.findById(id).map(EmpresaDocument::toDomain);
    }

    @Override
    public Optional<Empresa> buscarPorCnpj(String cnpj) {
        return repository.findByCnpj(cnpj).map(EmpresaDocument::toDomain);
    }

    @Override
    public boolean existePorCnpj(String cnpj) {
        return repository.existsByCnpj(cnpj);
    }

    @Override
    public boolean existePorCnpjEIdDiferente(String cnpj, String id) {
        return repository.existsByCnpjAndIdNot(cnpj, id);
    }

    @Override
    public Empresa salvar(Empresa empresa) {
        return EmpresaDocument.toDomain(repository.save(EmpresaDocument.fromDomain(empresa)));
    }

    @Override
    public Empresa atualizar(String id, Empresa empresa) {
        EmpresaDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Empresa não encontrada: " + id));

        return EmpresaDocument.toDomain(repository.save(document.atualizar(empresa)));
    }

    @Override
    public void deletar(String id) {
        if (!repository.existsById(id)) {
            throw new EntidadeNotFoundException("Empresa não encontrada: " + id);
        }

        repository.deleteById(id);
    }
}
