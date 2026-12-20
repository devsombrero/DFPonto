package br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo;

import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;

public interface AtualizarCargoInputPort {
    RetornoCargo atualizar(String id, Cargo cargo);
}
