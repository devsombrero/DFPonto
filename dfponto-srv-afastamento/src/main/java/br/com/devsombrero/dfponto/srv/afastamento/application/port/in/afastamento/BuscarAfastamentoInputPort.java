package br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;

import java.util.List;

public interface BuscarAfastamentoInputPort {

    RetornoAfastamento buscarPorId(String id);

    List<RetornoAfastamento> buscarPorVinculoId(String vinculoId);
}
