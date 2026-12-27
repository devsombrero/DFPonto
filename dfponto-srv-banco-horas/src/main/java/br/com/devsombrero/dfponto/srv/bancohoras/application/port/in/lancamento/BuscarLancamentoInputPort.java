package br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;

public interface BuscarLancamentoInputPort {

    RetornoLancamento buscarPorId(String id);
}
