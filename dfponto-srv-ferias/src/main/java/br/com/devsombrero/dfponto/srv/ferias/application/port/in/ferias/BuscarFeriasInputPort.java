package br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;

import java.util.List;

public interface BuscarFeriasInputPort {

    RetornoFerias buscarPorId(String id);

    List<RetornoFerias> buscarPorVinculoId(String vinculoId);
}
