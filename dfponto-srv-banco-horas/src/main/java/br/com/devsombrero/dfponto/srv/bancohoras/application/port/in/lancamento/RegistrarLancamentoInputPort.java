package br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;

import java.time.LocalDate;

public interface RegistrarLancamentoInputPort {

    RetornoLancamento registrar(String vinculoId, LocalDate data, TipoLancamento tipo, Integer minutos, String justificativa);
}
