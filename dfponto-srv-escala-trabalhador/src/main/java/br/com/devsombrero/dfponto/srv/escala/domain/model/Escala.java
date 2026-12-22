package br.com.devsombrero.dfponto.srv.escala.domain.model;

import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.com.devsombrero.dfponto.srv.escala.utils.PersistenceUtils.valorOuAtual;

public record Escala(
        String id,
        String vinculoId,
        String jornadaId,
        LocalDate dataInicio,
        LocalDate dataFim,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public Escala(String vinculoId, String jornadaId, LocalDate dataInicio, LocalDate dataFim) {
        this(null, vinculoId, jornadaId, dataInicio, dataFim, null, null);
    }

    public void validarPeriodo() {
        if (dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new EntidadeUnprocessableException("Data de fim não pode ser anterior à data de início");
        }
    }

    public boolean vigenteEm(LocalDate data) {
        return !data.isBefore(dataInicio) && (dataFim == null || !data.isAfter(dataFim));
    }

    public boolean sobrepoe(Escala outra) {
        return (outra.dataFim() == null || !dataInicio.isAfter(outra.dataFim()))
                && (dataFim == null || !outra.dataInicio().isAfter(dataFim));
    }

    public Escala mesclar(Escala alteracao) {
        return new Escala(
                id,
                vinculoId,
                valorOuAtual(jornadaId, alteracao.jornadaId()),
                valorOuAtual(dataInicio, alteracao.dataInicio()),
                valorOuAtual(dataFim, alteracao.dataFim()),
                dataCriacao,
                dataAtualizacao
        );
    }
}
