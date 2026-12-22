package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao.ApuracaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApuracaoPersistenceAdapter implements ApuracaoPersistenceOutputPort {

    private final ApuracaoMongoRepository repository;

    @Override
    public Optional<ApuracaoDiaria> buscarPorId(String id) {
        return repository.findById(id).map(ApuracaoDocument::toDomain);
    }

    @Override
    public Optional<ApuracaoDiaria> buscarPorVinculoEData(String vinculoId, LocalDate data) {
        return repository.findByVinculoIdAndData(vinculoId, data).map(ApuracaoDocument::toDomain);
    }

    @Override
    public Paginado<ApuracaoDiaria> buscarPorPeriodo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    ) {
        Page<ApuracaoDocument> page = repository.buscarPorPeriodo(
                vinculoId,
                dataInicio,
                dataFim,
                PageRequest.of(paginaAtual, tamanhoPagina, Sort.by("data").ascending())
        );
        return new Paginado<>(
                page.getContent().stream().map(ApuracaoDocument::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public ApuracaoDiaria salvar(ApuracaoDiaria apuracao) {
        return repository.save(ApuracaoDocument.fromDomain(apuracao)).toDomain();
    }

    @Override
    public void remover(String id) {
        repository.deleteById(id);
    }
}
