package br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;

public interface BuscarVinculoPaginadoInputPort {

    Paginado<RetornoVinculo> buscarPaginado(int tamanhoPagina, int paginaAtual);
}
