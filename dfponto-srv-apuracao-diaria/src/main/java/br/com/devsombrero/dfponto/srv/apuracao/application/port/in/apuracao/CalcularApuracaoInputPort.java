package br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CalcularApuracaoInputPort {

    Optional<RetornoApuracao> calcular(String vinculoId, LocalDate data);

    List<RetornoApuracao> calcularPeriodo(String vinculoId, LocalDate dataInicio, LocalDate dataFim);

    List<RetornoApuracao> calcularDia(LocalDate data);
}
