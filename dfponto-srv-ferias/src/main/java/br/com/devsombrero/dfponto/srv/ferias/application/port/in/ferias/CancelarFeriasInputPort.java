package br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;

public interface CancelarFeriasInputPort {

    RetornoFerias cancelar(String id, String motivo);
}
