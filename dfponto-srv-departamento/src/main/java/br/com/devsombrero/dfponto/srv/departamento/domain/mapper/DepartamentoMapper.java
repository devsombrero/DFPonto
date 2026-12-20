package br.com.devsombrero.dfponto.srv.departamento.domain.mapper;

import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;

public final class DepartamentoMapper {

    private DepartamentoMapper() {
    }

    public static RetornoDepartamento toResponse(Departamento departamento) {
        return new RetornoDepartamento(
                departamento.id(),
                departamento.nome(),
                departamento.codigo(),
                departamento.descricao(),
                departamento.centroCusto(),
                departamento.status(),
                departamento.dataCriacao(),
                departamento.dataAtualizacao()
        );
    }
}
