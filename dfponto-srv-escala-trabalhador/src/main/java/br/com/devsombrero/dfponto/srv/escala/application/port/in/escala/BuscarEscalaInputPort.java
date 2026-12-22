package br.com.devsombrero.dfponto.srv.escala.application.port.in.escala;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;

import java.time.LocalDate;
import java.util.List;

public interface BuscarEscalaInputPort {

    RetornoEscala buscarPorId(String id);

    List<RetornoEscala> buscarPorVinculoId(String vinculoId);

    RetornoEscala buscarVigente(String vinculoId, LocalDate data);
}
