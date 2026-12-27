package br.com.devsombrero.dfponto.srv.bancohoras.domain.model;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.OrigemLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Lancamento(
        String id,
        String vinculoId,
        LocalDate data,
        TipoLancamento tipo,
        int minutos,
        OrigemLancamento origem,
        String apuracaoId,
        String justificativa,
        LocalDateTime dataRegistro
) {
    private static final String PREFIXO_AUTOMATICO = "apuracao_";

    public static String idAutomatico(String apuracaoId) {
        return PREFIXO_AUTOMATICO + apuracaoId;
    }

    public static Lancamento automatico(
            String apuracaoId,
            String vinculoId,
            LocalDate data,
            int saldoMinutos,
            LocalDateTime agora
    ) {
        return new Lancamento(
                idAutomatico(apuracaoId),
                vinculoId,
                data,
                saldoMinutos > 0 ? TipoLancamento.CREDITO : TipoLancamento.DEBITO,
                saldoMinutos,
                OrigemLancamento.AUTOMATICA,
                apuracaoId,
                null,
                agora
        );
    }

    public static Lancamento manual(
            String vinculoId,
            LocalDate data,
            TipoLancamento tipo,
            int minutos,
            String justificativa,
            LocalDateTime agora
    ) {
        return new Lancamento(
                null,
                vinculoId,
                data,
                tipo,
                tipo.consomeSaldo() ? -minutos : minutos,
                OrigemLancamento.MANUAL,
                null,
                justificativa.trim(),
                agora
        );
    }

    public boolean automatico() {
        return origem == OrigemLancamento.AUTOMATICA;
    }
}
