package br.com.devsombrero.dfponto.srv.ferias.domain.model;

import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.com.devsombrero.dfponto.srv.ferias.utils.PersistenceUtils.valorOuAtual;

public record Ferias(
        String id,
        String vinculoId,
        LocalDate periodoAquisitivoInicio,
        LocalDate dataInicio,
        Integer dias,
        Integer diasAbono,
        String observacao,
        StatusFerias status,
        String motivoCancelamento,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
    public static final int DIAS_MINIMOS = 5;
    public static final int DIAS_DIREITO = 30;
    public static final int ABONO_MAXIMO = 10;

    public Ferias(
            String vinculoId,
            LocalDate periodoAquisitivoInicio,
            LocalDate dataInicio,
            Integer dias,
            Integer diasAbono,
            String observacao
    ) {
        this(null, vinculoId, periodoAquisitivoInicio, dataInicio, dias, diasAbono, observacao,
                StatusFerias.PROGRAMADA, null, null, null);
    }

    public LocalDate periodoAquisitivoFim() {
        return periodoAquisitivoInicio.plusYears(1).minusDays(1);
    }

    public LocalDate dataFim() {
        return dataInicio.plusDays(dias - 1L);
    }

    public int diasConsumidos() {
        return dias + diasAbono;
    }

    public boolean programada() {
        return status == StatusFerias.PROGRAMADA;
    }

    public void validarPeriodo() {
        if (dias < DIAS_MINIMOS || dias > DIAS_DIREITO) {
            throw new EntidadeUnprocessableException(
                    "Férias devem ter de " + DIAS_MINIMOS + " a " + DIAS_DIREITO + " dias");
        }
        if (diasAbono < 0 || diasAbono > ABONO_MAXIMO) {
            throw new EntidadeUnprocessableException(
                    "O abono pecuniário deve ter de 0 a " + ABONO_MAXIMO + " dias");
        }
        if (!dataInicio.isAfter(periodoAquisitivoFim())) {
            throw new EntidadeUnprocessableException(
                    "As férias só podem começar após o fim do período aquisitivo (" + periodoAquisitivoFim() + ")");
        }
    }

    public boolean mesmoPeriodoAquisitivo(Ferias outra) {
        return periodoAquisitivoInicio.equals(outra.periodoAquisitivoInicio());
    }

    public boolean aquisitivoConflitante(Ferias outra) {
        return !mesmoPeriodoAquisitivo(outra)
                && !periodoAquisitivoInicio.isAfter(outra.periodoAquisitivoFim())
                && !outra.periodoAquisitivoInicio().isAfter(periodoAquisitivoFim());
    }

    public boolean sobrepoe(Ferias outra) {
        return !dataInicio.isAfter(outra.dataFim()) && !outra.dataInicio().isAfter(dataFim());
    }

    public Ferias comAbonoPadrao() {
        return diasAbono != null ? this : new Ferias(id, vinculoId, periodoAquisitivoInicio, dataInicio, dias, 0,
                observacao, status, motivoCancelamento, dataCriacao, dataAtualizacao);
    }

    public Ferias mesclar(Ferias alteracao) {
        return new Ferias(
                id,
                vinculoId,
                valorOuAtual(periodoAquisitivoInicio, alteracao.periodoAquisitivoInicio()),
                valorOuAtual(dataInicio, alteracao.dataInicio()),
                valorOuAtual(dias, alteracao.dias()),
                valorOuAtual(diasAbono, alteracao.diasAbono()),
                valorOuAtual(observacao, alteracao.observacao()),
                status,
                motivoCancelamento,
                dataCriacao,
                dataAtualizacao
        );
    }

    public Ferias cancelar(String motivo) {
        return new Ferias(id, vinculoId, periodoAquisitivoInicio, dataInicio, dias, diasAbono, observacao,
                StatusFerias.CANCELADA, motivo.trim(), dataCriacao, dataAtualizacao);
    }
}
