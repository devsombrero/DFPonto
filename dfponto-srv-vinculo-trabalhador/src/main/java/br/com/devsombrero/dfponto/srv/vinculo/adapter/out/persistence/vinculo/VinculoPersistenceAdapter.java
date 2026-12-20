package br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VinculoPersistenceAdapter implements VinculoPersistenceOutputPort {

    private final VinculoMongoRepository repository;

    @Override
    public Paginado<Vinculo> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        Page<VinculoDocument> page = repository.findAll(
                PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("dataAdmissao").descending().and(Sort.by("id")))
        );
        return new Paginado<>(
                page.getContent().stream().map(VinculoDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public Optional<Vinculo> buscarPorId(String id) {
        return repository.findById(id).map(VinculoDocument::toDomain);
    }

    @Override
    public List<Vinculo> buscarPorTrabalhadorId(String trabalhadorId) {
        return repository.findByTrabalhadorIdOrderByDataAdmissaoDesc(trabalhadorId).stream()
                .map(VinculoDocument::toDomain)
                .toList();
    }

    @Override
    public boolean existeMatricula(String empresaId, String matricula, String idIgnorado) {
        return idIgnorado == null
                ? repository.existsByEmpresaIdAndMatricula(empresaId, matricula)
                : repository.existsByEmpresaIdAndMatriculaAndIdNot(empresaId, matricula, idIgnorado);
    }

    @Override
    public boolean existeVinculoAtivo(String trabalhadorId, String empresaId, String idIgnorado) {
        return idIgnorado == null
                ? repository.existsByTrabalhadorIdAndEmpresaIdAndStatus(
                        trabalhadorId, empresaId, StatusVinculo.ATIVO)
                : repository.existsByTrabalhadorIdAndEmpresaIdAndStatusAndIdNot(
                        trabalhadorId, empresaId, StatusVinculo.ATIVO, idIgnorado);
    }

    @Override
    public Vinculo salvar(Vinculo vinculo) {
        return VinculoDocument.toDomain(repository.save(VinculoDocument.fromDomain(vinculo)));
    }

    @Override
    public Vinculo atualizar(String id, Vinculo vinculo) {
        VinculoDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Vínculo não encontrado: " + id));
        return VinculoDocument.toDomain(repository.save(document.atualizar(vinculo)));
    }

    @Override
    public void deletar(String id) {
        if (!repository.existsById(id)) {
            throw new EntidadeNotFoundException("Vínculo não encontrado: " + id);
        }
        repository.deleteById(id);
    }
}
