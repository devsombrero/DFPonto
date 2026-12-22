package br.com.devsombrero.dfponto.srv.apuracao.domain.model;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public record JornadaReplica(String id, int toleranciaMinutos, List<DiaJornadaReplica> dias) {

    public Optional<DiaJornadaReplica> dia(DayOfWeek diaSemana) {
        return dias.stream().filter(dia -> dia.diaSemana() == diaSemana).findFirst();
    }
}
