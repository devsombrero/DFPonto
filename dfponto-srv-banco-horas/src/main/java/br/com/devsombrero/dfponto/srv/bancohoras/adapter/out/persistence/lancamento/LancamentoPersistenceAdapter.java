package br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LancamentoPersistenceAdapter implements LancamentoPersistenceOutputPort {

    private final LancamentoMongoRepository repository;

    public LancamentoPersistenceAdapter(final LancamentoMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Lancamento> buscarPorId(String id) {
        return repository.findById(id).map(LancamentoDocument::toDomain);
    }

    @Override
    public Lancamento salvar(Lancamento lancamento) {
        return repository.save(LancamentoDocument.fromDomain(lancamento)).toDomain();
    }

    @Override
    public void remover(String id) {
        repository.deleteById(id);
    }

    @Override
    public long saldo(String vinculoId) {
        return valor(repository.somarSaldo(vinculoId));
    }

    @Override
    public long saldoAntesDe(String vinculoId, LocalDate data) {
        return valor(repository.somarSaldoAntesDe(vinculoId, data));
    }

    @Override
    public List<Lancamento> buscarPorPeriodo(String vinculoId, LocalDate dataInicio, LocalDate dataFim) {
        return repository.buscarPorPeriodo(vinculoId, dataInicio, dataFim).stream()
                .map(LancamentoDocument::toDomain)
                .toList();
    }

    private static long valor(Long total) {
        return total == null ? 0 : total;
    }
}
