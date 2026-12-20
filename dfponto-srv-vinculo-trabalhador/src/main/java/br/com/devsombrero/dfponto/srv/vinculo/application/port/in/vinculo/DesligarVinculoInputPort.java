package br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;

import java.time.LocalDate;

public interface DesligarVinculoInputPort {

    RetornoVinculo desligar(String id, LocalDate dataDemissao, String motivoDesligamento);
}
