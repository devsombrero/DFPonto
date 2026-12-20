package br.com.devsombrero.dfponto.srv.departamento.application.port.out.crud;

import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;

import java.util.Optional;

public interface CrudPersistenceOutputPort<T, ID> {
    Paginado<T> buscarPaginado(int tamanhoPagina, int paginaAtual);
    Optional<T> buscarPorId(ID id);
    T salvar(T entidade);
    T atualizar(ID id, T entidade);
    void deletar(ID id);
}
