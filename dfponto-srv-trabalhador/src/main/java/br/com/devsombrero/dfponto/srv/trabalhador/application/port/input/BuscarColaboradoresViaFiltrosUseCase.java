package br.com.devsombrero.dfponto.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;

public interface BuscarColaboradoresViaFiltrosUseCase {
    Paginado<Colaborador> buscar(RequisicaoFiltroColaborador requisicao);
}
