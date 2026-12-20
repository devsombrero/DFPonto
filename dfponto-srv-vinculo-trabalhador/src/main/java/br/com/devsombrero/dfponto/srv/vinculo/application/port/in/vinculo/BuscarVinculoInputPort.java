package br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;

import java.util.List;

public interface BuscarVinculoInputPort {

    RetornoVinculo buscarPorId(String id);

    List<RetornoVinculo> buscarPorTrabalhadorId(String trabalhadorId);
}
