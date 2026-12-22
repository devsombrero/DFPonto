package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao.MarcacaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MarcacaoPersistenceAdapter implements MarcacaoPersistenceOutputPort {

    private final MarcacaoMongoRepository repository;

    @Override
    public Optional<Marcacao> buscarPorId(String id) {
        return repository.findById(id).map(MarcacaoDocument::toDomain);
    }

    @Override
    public Paginado<Marcacao> buscarPorPeriodo(
            String vinculoId,
            LocalDateTime inicio,
            LocalDateTime fim,
            int tamanhoPagina,
            int paginaAtual
    ) {
        Page<MarcacaoDocument> page = repository.buscarPorPeriodo(
                vinculoId,
                inicio,
                fim,
                PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("dataHora", "nsr").ascending())
        );
        return new Paginado<>(
                page.getContent().stream().map(MarcacaoDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public long ultimoNsr(String vinculoId) {
        return repository.findTopByVinculoIdOrderByNsrDesc(vinculoId)
                .map(MarcacaoDocument::nsr)
                .orElse(0L);
    }

    @Override
    public boolean existeValidaNoMinuto(String vinculoId, LocalDateTime dataHora) {
        return repository.existsByVinculoIdAndDataHoraAndStatus(vinculoId, dataHora, StatusMarcacao.VALIDA);
    }

    @Override
    public Marcacao salvar(Marcacao marcacao) {
        return MarcacaoDocument.toDomain(repository.save(MarcacaoDocument.fromDomain(marcacao)));
    }

    @Override
    public Marcacao desconsiderar(String id, Marcacao marcacao) {
        MarcacaoDocument document = repository.findById(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Marcação não encontrada: " + id));
        return MarcacaoDocument.toDomain(repository.save(document.desconsiderar(marcacao)));
    }
}
