package br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;

public interface AtualizarJornadaInputPort {
    RetornoJornada atualizar(String id, Jornada jornada);
}
