package br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo;

import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;

public interface BuscarCargoInputPort {
    RetornoCargo buscarPorId(String id);
}
