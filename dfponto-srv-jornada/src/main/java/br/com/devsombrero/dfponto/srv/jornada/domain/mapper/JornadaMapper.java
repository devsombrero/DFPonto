package br.com.devsombrero.dfponto.srv.jornada.domain.mapper;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoDiaJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.DiaJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;

public final class JornadaMapper {

    private JornadaMapper() {
    }

    public static RetornoJornada toResponse(Jornada jornada) {
        return new RetornoJornada(
                jornada.id(),
                jornada.descricao(),
                jornada.toleranciaMinutos(),
                jornada.dias().stream().map(JornadaMapper::toResponse).toList(),
                jornada.cargaSemanalMinutos(),
                jornada.dataCriacao(),
                jornada.dataAtualizacao()
        );
    }

    private static RetornoDiaJornada toResponse(DiaJornada dia) {
        return new RetornoDiaJornada(
                dia.diaSemana(),
                dia.folga(),
                dia.entrada(),
                dia.saidaIntervalo(),
                dia.retornoIntervalo(),
                dia.saida(),
                dia.cargaMinutos()
        );
    }
}
