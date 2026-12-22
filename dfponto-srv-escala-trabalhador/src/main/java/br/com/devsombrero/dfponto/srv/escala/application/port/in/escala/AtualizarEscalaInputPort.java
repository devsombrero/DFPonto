package br.com.devsombrero.dfponto.srv.escala.application.port.in.escala;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;

public interface AtualizarEscalaInputPort {

    RetornoEscala atualizar(String id, Escala escala);
}
