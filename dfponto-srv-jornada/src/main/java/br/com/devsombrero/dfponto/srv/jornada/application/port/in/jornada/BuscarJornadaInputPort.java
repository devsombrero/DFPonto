package br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;

public interface BuscarJornadaInputPort {
    RetornoJornada buscarPorId(String id);
    RetornoJornada buscarPorDescricao(String descricao);
}
