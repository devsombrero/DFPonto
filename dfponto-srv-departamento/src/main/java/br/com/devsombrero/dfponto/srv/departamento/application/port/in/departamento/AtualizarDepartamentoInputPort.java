package br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento;

import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;

public interface AtualizarDepartamentoInputPort {
    RetornoDepartamento atualizar(String id, Departamento departamento);
}
