package br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;

public interface CancelarAfastamentoInputPort {

    RetornoAfastamento cancelar(String id, String motivo);
}
