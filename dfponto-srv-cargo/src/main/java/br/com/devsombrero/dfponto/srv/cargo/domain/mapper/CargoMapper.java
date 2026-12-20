package br.com.devsombrero.dfponto.srv.cargo.domain.mapper;

import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;

public final class CargoMapper {

    private CargoMapper() {
    }

    public static RetornoCargo toResponse(Cargo cargo) {
        return new RetornoCargo(
                cargo.id(),
                cargo.nome(),
                cargo.cbo(),
                cargo.descricao(),
                cargo.nivel(),
                cargo.status(),
                cargo.dataCriacao(),
                cargo.dataAtualizacao()
        );
    }
}
