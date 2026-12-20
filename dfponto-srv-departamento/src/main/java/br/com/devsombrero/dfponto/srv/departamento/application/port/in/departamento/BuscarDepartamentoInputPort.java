package br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento;

import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;

public interface BuscarDepartamentoInputPort {
    RetornoDepartamento buscarPorId(String id);
    RetornoDepartamento buscarPorCodigo(String codigo);
}
