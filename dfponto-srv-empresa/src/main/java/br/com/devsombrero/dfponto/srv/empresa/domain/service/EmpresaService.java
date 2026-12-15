package br.com.devsombrero.dfponto.srv.empresa.domain.service;

import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;

public interface EmpresaService {
    Paginado<RetornoEmpresa> buscarPaginado(int tamanhoPagina, int paginaAtual);
    RetornoEmpresa cadastrar(Empresa empresa);
    RetornoEmpresa buscarPorId(String id);
    RetornoEmpresa buscarPorCnpj(String cnpj);
    RetornoEmpresa atualizar(String id, Empresa empresa);
    void apagar(String id);
}
