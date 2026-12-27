package br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;

public interface CadastrarAfastamentoInputPort {

    RetornoAfastamento cadastrar(Afastamento afastamento);
}
