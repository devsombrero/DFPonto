package br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada;

import br.com.devsombrero.dfponto.srv.jornada.application.port.out.jornada.JornadaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JornadaPersistenceAdapter implements JornadaPersistenceOutputPort {

    private final JornadaMongoRepository repository;

    @Override
    public Paginado<Jornada> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        Page<JornadaDocument> page = repository.findAll(PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("descricao")));

        return new Paginado<>(
                page.getContent().stream().map(JornadaDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public Optional<Jornada> buscarPorId(String id) {
        return repository.findById(id).map(JornadaDocument::toDomain);
    }

    @Override
    public Optional<Jornada> buscarPorDescricao(String descricao) {
        return repository.findByDescricaoNormalizada(JornadaDocument.normalizar(descricao))
                .map(JornadaDocument::toDomain);
    }

    @Override
    public boolean existePorDescricao(String descricao, String idIgnorado) {
        String normalizada = JornadaDocument.normalizar(descricao);
        return idIgnorado == null
                ? repository.existsByDescricaoNormalizada(normalizada)
                : repository.existsByDescricaoNormalizadaAndIdNot(normalizada, idIgnorado);
    }

    @Override
    public Jornada salvar(Jornada jornada) {
        return JornadaDocument.toDomain(repository.save(JornadaDocument.fromDomain(jornada)));
    }

    @Override
    public Jornada atualizar(String id, Jornada jornada) {
        JornadaDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Jornada não encontrada: " + id));

        return JornadaDocument.toDomain(repository.save(document.atualizar(jornada)));
    }

    @Override
    public void deletar(String id) {
        if (!repository.existsById(id)) {
            throw new EntidadeNotFoundException("Jornada não encontrada: " + id);
        }

        repository.deleteById(id);
    }
}
