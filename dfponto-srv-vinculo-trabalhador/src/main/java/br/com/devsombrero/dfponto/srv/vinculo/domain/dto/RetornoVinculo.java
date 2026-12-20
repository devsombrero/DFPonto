package br.com.devsombrero.dfponto.srv.vinculo.domain.dto;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RetornoVinculo(
        String id,
        String trabalhadorId,
        String empresaId,
        String cargoId,
        String departamentoId,
        String matricula,
        TipoContrato tipoContrato,
        LocalDate dataAdmissao,
        LocalDate dataFimPrevista,
        BigDecimal salario,
        Integer cargaHorariaSemanal,
        LocalDate dataDemissao,
        String motivoDesligamento,
        StatusVinculo status,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
