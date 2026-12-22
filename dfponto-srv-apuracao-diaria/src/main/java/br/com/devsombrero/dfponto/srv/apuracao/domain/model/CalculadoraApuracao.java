package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.SituacaoApuracao;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public final class CalculadoraApuracao {

    static final int LIMITE_TOLERANCIA_DIARIA = 10;

    private CalculadoraApuracao() {
    }

    public static ApuracaoDiaria calcular(
            String vinculoId,
            LocalDate data,
            DiaJornadaReplica dia,
            int toleranciaMinutos,
            List<LocalTime> marcacoes,
            boolean ferias,
            boolean afastado,
            LocalDateTime agora
    ) {
        List<LocalTime> batidas = marcacoes.stream().sorted().toList();
        int trabalhados = somaPares(batidas);
        boolean inconsistente = batidas.size() % 2 != 0;
        Resultado resultado;
        if (ferias) {
            resultado = new Resultado(SituacaoApuracao.FERIAS, 0, 0);
        } else if (afastado) {
            resultado = new Resultado(SituacaoApuracao.AFASTADO, 0, 0);
        } else if (dia.folga()) {
            resultado = new Resultado(SituacaoApuracao.FOLGA, 0, trabalhados);
        } else {
            int previstos = somaPares(dia.horarios());
            if (batidas.isEmpty()) {
                resultado = new Resultado(SituacaoApuracao.FALTA, previstos, -previstos);
            } else {
                int saldo = dentroDaTolerancia(dia.horarios(), batidas, toleranciaMinutos) ? 0 : trabalhados - previstos;
                resultado = new Resultado(SituacaoApuracao.NORMAL, previstos, saldo);
            }
        }
        return new ApuracaoDiaria(
                ApuracaoDiaria.idPara(vinculoId, data),
                vinculoId,
                data,
                batidas,
                resultado.previstos(),
                trabalhados,
                Math.max(resultado.saldo(), 0),
                Math.max(-resultado.saldo(), 0),
                resultado.saldo(),
                resultado.situacao(),
                inconsistente,
                agora
        );
    }

    static boolean dentroDaTolerancia(List<LocalTime> previstos, List<LocalTime> batidas, int toleranciaMinutos) {
        if (previstos.size() != batidas.size()) {
            return false;
        }
        int total = 0;
        for (int i = 0; i < previstos.size(); i++) {
            int desvio = (int) Math.abs(Duration.between(previstos.get(i), batidas.get(i)).toMinutes());
            if (desvio > toleranciaMinutos) {
                return false;
            }
            total += desvio;
        }
        return total <= LIMITE_TOLERANCIA_DIARIA;
    }

    static int somaPares(List<LocalTime> horarios) {
        int total = 0;
        for (int i = 0; i + 1 < horarios.size(); i += 2) {
            total += (int) Duration.between(horarios.get(i), horarios.get(i + 1)).toMinutes();
        }
        return total;
    }

    private record Resultado(SituacaoApuracao situacao, int previstos, int saldo) {
    }
}
