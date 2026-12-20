package br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento;

import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;

public interface BuscarDepartamentoPaginadoInputPort {
    Paginado<RetornoDepartamento> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusDepartamento status);
}
