package br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LancamentoPersistenceOutputPort {

    Optional<Lancamento> buscarPorId(String id);

    Lancamento salvar(Lancamento lancamento);

    void remover(String id);

    long saldo(String vinculoId);

    long saldoAntesDe(String vinculoId, LocalDate data);

    List<Lancamento> buscarPorPeriodo(String vinculoId, LocalDate dataInicio, LocalDate dataFim);
}
