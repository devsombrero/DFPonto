package br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;

import java.time.LocalDate;
import java.util.List;

public interface ReprocessarApuracaoInputPort {

    List<RetornoApuracao> reprocessar(String vinculoId, LocalDate dataInicio, LocalDate dataFim);
}
