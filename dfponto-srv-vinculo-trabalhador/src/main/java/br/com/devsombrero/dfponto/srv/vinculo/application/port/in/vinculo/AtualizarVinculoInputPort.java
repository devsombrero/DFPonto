package br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;

public interface AtualizarVinculoInputPort {

    RetornoVinculo atualizar(String id, Vinculo vinculo);
}
