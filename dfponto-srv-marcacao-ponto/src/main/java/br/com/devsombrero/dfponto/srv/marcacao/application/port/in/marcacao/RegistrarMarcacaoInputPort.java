package br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;

public interface RegistrarMarcacaoInputPort {

    RetornoMarcacao registrar(Marcacao marcacao);
}
