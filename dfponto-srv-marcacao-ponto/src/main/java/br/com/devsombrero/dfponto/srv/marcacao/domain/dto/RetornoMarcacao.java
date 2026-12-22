package br.com.devsombrero.dfponto.srv.marcacao.domain.dto;

import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;

import java.time.LocalDateTime;

public record RetornoMarcacao(
        String id,
        String vinculoId,
        LocalDateTime dataHora,
        OrigemMarcacao origem,
        Long nsr,
        StatusMarcacao status,
        String justificativa,
        String motivoDesconsideracao,
        LocalDateTime dataRegistro
) {
}
