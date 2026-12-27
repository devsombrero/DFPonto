package br.com.devsombrero.dfponto.srv.bancohoras.domain.service;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;

import java.time.LocalDate;

public interface BancoHorasService {

    RetornoLancamento registrar(String vinculoId, LocalDate data, TipoLancamento tipo, Integer minutos, String justificativa);

    void remover(String id);

    RetornoLancamento buscarPorId(String id);

    RetornoExtrato extrato(String vinculoId, LocalDate dataInicio, LocalDate dataFim);

    RetornoSaldo saldo(String vinculoId);
}
