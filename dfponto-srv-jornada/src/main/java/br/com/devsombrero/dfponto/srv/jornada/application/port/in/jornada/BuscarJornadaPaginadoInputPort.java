package br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;

public interface BuscarJornadaPaginadoInputPort {
    Paginado<RetornoJornada> buscarPaginado(int tamanhoPagina, int paginaAtual);
}
