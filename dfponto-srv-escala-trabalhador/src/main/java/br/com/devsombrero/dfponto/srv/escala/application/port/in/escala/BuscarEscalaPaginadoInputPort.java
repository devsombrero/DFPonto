package br.com.devsombrero.dfponto.srv.escala.application.port.in.escala;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;

public interface BuscarEscalaPaginadoInputPort {

    Paginado<RetornoEscala> buscarPaginado(int tamanhoPagina, int paginaAtual);
}
