package br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;

public interface DesconsiderarMarcacaoInputPort {

    RetornoMarcacao desconsiderar(String id, String justificativa);
}
