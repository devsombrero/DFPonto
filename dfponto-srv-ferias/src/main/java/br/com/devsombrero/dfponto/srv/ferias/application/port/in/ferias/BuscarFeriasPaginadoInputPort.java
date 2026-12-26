package br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;

public interface BuscarFeriasPaginadoInputPort {

    Paginado<RetornoFerias> buscarPaginado(int tamanhoPagina, int paginaAtual);
}
