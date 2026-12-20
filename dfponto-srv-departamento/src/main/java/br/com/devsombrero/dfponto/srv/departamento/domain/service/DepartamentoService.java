package br.com.devsombrero.dfponto.srv.departamento.domain.service;

import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;

public interface DepartamentoService {
    Paginado<RetornoDepartamento> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusDepartamento status);
    RetornoDepartamento cadastrar(Departamento departamento);
    RetornoDepartamento buscarPorId(String id);
    RetornoDepartamento buscarPorCodigo(String codigo);
    RetornoDepartamento atualizar(String id, Departamento departamento);
    void apagar(String id);
}
