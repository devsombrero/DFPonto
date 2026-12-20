package br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CargoPersistenceAdapter implements CargoPersistenceOutputPort {

    private final CargoMongoRepository repository;

    @Override
    public Paginado<Cargo> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return paginar(repository.findAll(PageRequest.of(paginaAtual, tamanhoPagina)));
    }

    @Override
    public Paginado<Cargo> buscarPaginadoPorStatus(StatusCargo status, int tamanhoPagina, int paginaAtual) {
        return paginar(repository.findByStatus(status, PageRequest.of(paginaAtual, tamanhoPagina)));
    }

    @Override
    public Optional<Cargo> buscarPorId(String id) {
        return repository.findById(id).map(CargoDocument::toDomain);
    }

    @Override
    public boolean existePorNome(String nome) {
        return repository.existsByNomeNormalizado(CargoDocument.normalizar(nome));
    }

    @Override
    public boolean existePorNomeEIdDiferente(String nome, String id) {
        return repository.existsByNomeNormalizadoAndIdNot(CargoDocument.normalizar(nome), id);
    }

    @Override
    public Cargo salvar(Cargo cargo) {
        return CargoDocument.toDomain(repository.save(CargoDocument.fromDomain(cargo)));
    }

    @Override
    public Cargo atualizar(String id, Cargo cargo) {
        CargoDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Cargo não encontrado: " + id));

        return CargoDocument.toDomain(repository.save(document.atualizar(cargo)));
    }

    @Override
    public void deletar(String id) {
        if (!repository.existsById(id)) {
            throw new EntidadeNotFoundException("Cargo não encontrado: " + id);
        }

        repository.deleteById(id);
    }

    private Paginado<Cargo> paginar(Page<CargoDocument> page) {
        return new Paginado<>(
                page.getContent().stream().map(CargoDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }
}
