package br.com.devsombrero.dfponto.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoAtualizacaoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;

public interface AtualizarColaboradorUseCase {
    RetornoColaborador atualizar(String id, RequisicaoAtualizacaoColaborador requisicao);
}
