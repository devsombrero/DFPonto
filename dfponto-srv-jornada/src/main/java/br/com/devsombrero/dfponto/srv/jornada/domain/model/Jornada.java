package br.com.devsombrero.dfponto.srv.jornada.domain.model;

import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeUnprocessableException;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static br.com.devsombrero.dfponto.srv.jornada.utils.PersistenceUtils.valorOuAtual;

public record Jornada(
        String id,
        String descricao,
        Integer toleranciaMinutos,
        List<DiaJornada> dias,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {

    public static final int CARGA_SEMANAL_MAXIMA = 2640;

    public Jornada(String descricao, Integer toleranciaMinutos, List<DiaJornada> dias) {
        this(null, descricao, toleranciaMinutos, dias, null, null);
    }

    public int cargaSemanalMinutos() {
        return dias.stream().mapToInt(DiaJornada::cargaMinutos).sum();
    }

    public Jornada mesclar(Jornada alteracao) {
        return new Jornada(
                id,
                valorOuAtual(descricao, alteracao.descricao()),
                valorOuAtual(toleranciaMinutos, alteracao.toleranciaMinutos()),
                valorOuAtual(dias, alteracao.dias()),
                dataCriacao,
                dataAtualizacao
        );
    }

    public void validar() {
        Set<DayOfWeek> informados = EnumSet.noneOf(DayOfWeek.class);
        for (DiaJornada dia : dias) {
            if (!informados.add(dia.diaSemana())) {
                throw new EntidadeUnprocessableException("Dia da semana repetido: " + dia.diaSemana());
            }
            dia.validar();
        }
        if (informados.size() != DayOfWeek.values().length) {
            throw new EntidadeUnprocessableException("A jornada deve ter os 7 dias da semana");
        }
        if (dias.stream().noneMatch(DiaJornada::folga)) {
            throw new EntidadeUnprocessableException("A jornada deve ter ao menos um dia de folga (DSR)");
        }
        if (cargaSemanalMinutos() > CARGA_SEMANAL_MAXIMA) {
            throw new EntidadeUnprocessableException(
                    "A carga semanal não pode passar de 44 horas (2640 minutos)");
        }
    }
}
