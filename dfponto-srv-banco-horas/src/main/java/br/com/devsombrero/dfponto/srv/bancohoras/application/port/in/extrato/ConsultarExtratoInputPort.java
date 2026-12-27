package br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.extrato;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;

import java.time.LocalDate;

public interface ConsultarExtratoInputPort {

    RetornoExtrato extrato(String vinculoId, LocalDate dataInicio, LocalDate dataFim);

    RetornoSaldo saldo(String vinculoId);
}
