package br.com.devsombrero.dfponto.srv.marcacao.domain.model;

import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeUnprocessableException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record Marcacao(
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

    private static final Duration TOLERANCIA_RELOGIO = Duration.ofMinutes(1);

    public Marcacao(String vinculoId, LocalDateTime dataHora, OrigemMarcacao origem, String justificativa) {
        this(null, vinculoId, dataHora, origem, null, null, justificativa, null, null);
    }

    public Marcacao normalizada() {
        return new Marcacao(id, vinculoId, dataHora.truncatedTo(ChronoUnit.MINUTES), origem, nsr, status,
                justificativa, motivoDesconsideracao, dataRegistro);
    }

    public void validarRegistro(LocalDateTime agora) {
        if (dataHora.isAfter(agora.plus(TOLERANCIA_RELOGIO))) {
            throw new EntidadeUnprocessableException("A marcação não pode estar no futuro");
        }
        if (origem == OrigemMarcacao.AJUSTE && vazio(justificativa)) {
            throw new EntidadeUnprocessableException("Marcação de AJUSTE exige justificativa");
        }
    }

    public Marcacao registrada(long proximoNsr) {
        return new Marcacao(id, vinculoId, dataHora, origem, proximoNsr, StatusMarcacao.VALIDA,
                justificativa, null, dataRegistro);
    }

    public Marcacao desconsiderada(String motivo) {
        if (status == StatusMarcacao.DESCONSIDERADA) {
            throw new EntidadeUnprocessableException("A marcação já foi desconsiderada");
        }
        if (vazio(motivo)) {
            throw new EntidadeUnprocessableException("Justificativa é obrigatória para desconsiderar a marcação");
        }
        return new Marcacao(id, vinculoId, dataHora, origem, nsr, StatusMarcacao.DESCONSIDERADA,
                justificativa, motivo, dataRegistro);
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
