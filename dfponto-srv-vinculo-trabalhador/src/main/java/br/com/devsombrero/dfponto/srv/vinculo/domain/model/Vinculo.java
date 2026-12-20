package br.com.devsombrero.dfponto.srv.vinculo.domain.model;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.com.devsombrero.dfponto.srv.vinculo.utils.PersistenceUtils.valorOuAtual;

public record Vinculo(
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

    public Vinculo(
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
            StatusVinculo status
    ) {
        this(null, trabalhadorId, empresaId, cargoId, departamentoId, matricula, tipoContrato,
                dataAdmissao, dataFimPrevista, salario, cargaHorariaSemanal, null, null, status, null, null);
    }

    public Vinculo comStatus(StatusVinculo novoStatus) {
        return new Vinculo(id, trabalhadorId, empresaId, cargoId, departamentoId, matricula, tipoContrato,
                dataAdmissao, dataFimPrevista, salario, cargaHorariaSemanal, dataDemissao,
                motivoDesligamento, novoStatus, dataCriacao, dataAtualizacao);
    }

    public Vinculo mesclar(Vinculo alteracao) {
        return new Vinculo(
                id,
                trabalhadorId,
                empresaId,
                valorOuAtual(cargoId, alteracao.cargoId()),
                valorOuAtual(departamentoId, alteracao.departamentoId()),
                valorOuAtual(matricula, alteracao.matricula()),
                valorOuAtual(tipoContrato, alteracao.tipoContrato()),
                valorOuAtual(dataAdmissao, alteracao.dataAdmissao()),
                valorOuAtual(dataFimPrevista, alteracao.dataFimPrevista()),
                valorOuAtual(salario, alteracao.salario()),
                valorOuAtual(cargaHorariaSemanal, alteracao.cargaHorariaSemanal()),
                dataDemissao,
                motivoDesligamento,
                valorOuAtual(status, alteracao.status()),
                dataCriacao,
                dataAtualizacao
        );
    }

    public Vinculo desligar(LocalDate novaDataDemissao, String motivo) {
        return new Vinculo(id, trabalhadorId, empresaId, cargoId, departamentoId, matricula, tipoContrato,
                dataAdmissao, dataFimPrevista, salario, cargaHorariaSemanal, novaDataDemissao,
                motivo, StatusVinculo.DESLIGADO, dataCriacao, dataAtualizacao);
    }

    public void validarContrato() {
        if (!tipoContrato.exigeDataFim()) {
            return;
        }
        if (dataFimPrevista == null) {
            throw new EntidadeUnprocessableException(
                    "Data de fim prevista é obrigatória para contrato " + tipoContrato
            );
        }
        if (!dataFimPrevista.isAfter(dataAdmissao)) {
            throw new EntidadeUnprocessableException(
                    "Data de fim prevista deve ser posterior à data de admissão"
            );
        }
        LocalDate dataFimMaxima = tipoContrato.dataFimMaxima(dataAdmissao);
        if (dataFimPrevista.isAfter(dataFimMaxima)) {
            throw new EntidadeUnprocessableException(
                    "Contrato " + tipoContrato + " deve terminar até " + dataFimMaxima
            );
        }
    }
}
