package br.com.devsombrero.dfponto.srv.afastamento.domain.model;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static br.com.devsombrero.dfponto.srv.afastamento.utils.PersistenceUtils.valorOuAtual;

public record Afastamento(
        String id,
        String vinculoId,
        TipoAfastamento tipo,
        LocalDate dataInicio,
        LocalDate dataFim,
        String cid,
        String observacao,
        StatusAfastamento status,
        String motivoCancelamento,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public Afastamento(
            String vinculoId,
            TipoAfastamento tipo,
            LocalDate dataInicio,
            LocalDate dataFim,
            String cid,
            String observacao
    ) {
        this(null, vinculoId, tipo, dataInicio, dataFim, cid, observacao,
                StatusAfastamento.ATIVO, null, null, null);
    }

    public void validarPeriodo() {
        if (dataFim == null) {
            if (tipo.exigeDataFim()) {
                throw new EntidadeUnprocessableException("Data de fim é obrigatória para " + tipo);
            }
            return;
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new EntidadeUnprocessableException("Data de fim não pode ser anterior à data de início");
        }
        Integer maximo = tipo.diasMaximos();
        if (maximo != null && ChronoUnit.DAYS.between(dataInicio, dataFim) + 1 > maximo) {
            throw new EntidadeUnprocessableException(
                    "O afastamento " + tipo + " permite no máximo " + maximo + " dia(s)");
        }
    }

    public boolean ativo() {
        return status == StatusAfastamento.ATIVO;
    }

    public boolean sobrepoe(Afastamento outro) {
        return (outro.dataFim() == null || !dataInicio.isAfter(outro.dataFim()))
                && (dataFim == null || !outro.dataInicio().isAfter(dataFim));
    }

    public Afastamento mesclar(Afastamento alteracao) {
        return new Afastamento(
                id,
                vinculoId,
                valorOuAtual(tipo, alteracao.tipo()),
                valorOuAtual(dataInicio, alteracao.dataInicio()),
                valorOuAtual(dataFim, alteracao.dataFim()),
                valorOuAtual(cid, alteracao.cid()),
                valorOuAtual(observacao, alteracao.observacao()),
                status,
                motivoCancelamento,
                dataCriacao,
                dataAtualizacao
        );
    }

    public Afastamento cancelar(String motivo) {
        return new Afastamento(
                id,
                vinculoId,
                tipo,
                dataInicio,
                dataFim,
                cid,
                observacao,
                StatusAfastamento.CANCELADO,
                motivo.trim(),
                dataCriacao,
                dataAtualizacao
        );
    }
}
