package br.com.devsombrero.dfponto.srv.jornada.support;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.mapper.JornadaMapper;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.DiaJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class JornadaFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a7";
    public static final String DESCRICAO = "Comercial 44h";
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private JornadaFixture() {
    }

    public static LocalTime h(String horario) {
        return horario == null ? null : LocalTime.parse(horario);
    }

    public static DiaJornada dia(DayOfWeek dia, String entrada, String saidaIntervalo, String retornoIntervalo, String saida) {
        return new DiaJornada(dia, false, h(entrada), h(saidaIntervalo), h(retornoIntervalo), h(saida));
    }

    public static DiaJornada diaUtil(DayOfWeek dia) {
        return dia(dia, "08:00", "12:00", "13:00", "17:00");
    }

    public static List<DiaJornada> semana() {
        List<DiaJornada> dias = new ArrayList<>();
        for (DayOfWeek dia : DayOfWeek.values()) {
            if (dia == DayOfWeek.SATURDAY) {
                dias.add(dia(dia, "08:00", null, null, "12:00"));
            } else if (dia == DayOfWeek.SUNDAY) {
                dias.add(DiaJornada.deFolga(dia));
            } else {
                dias.add(diaUtil(dia));
            }
        }
        return dias;
    }

    public static List<DiaJornada> semanaCom(DayOfWeek substituido, DiaJornada substituto) {
        return semana().stream().map(d -> d.diaSemana() == substituido ? substituto : d).toList();
    }

    public static Jornada jornadaNova() {
        return new Jornada(DESCRICAO, 10, semana());
    }

    public static Jornada jornadaSalva() {
        return new Jornada(ID, DESCRICAO, 10, semana(), DATA, DATA);
    }

    public static RetornoJornada retornoJornada() {
        return JornadaMapper.toResponse(jornadaSalva());
    }

    public static String jsonDias() {
        return semana().stream().map(JornadaFixture::jsonDia).collect(Collectors.joining(",", "[", "]"));
    }

    public static String json(String descricao) {
        return "{\"descricao\":\"" + descricao + "\",\"toleranciaMinutos\":10,\"dias\":" + jsonDias() + "}";
    }

    public static String jsonValido() {
        return json(DESCRICAO);
    }

    private static String jsonDia(DiaJornada d) {
        return "{\"diaSemana\":\"" + d.diaSemana() + "\",\"folga\":" + d.folga()
                + campo("entrada", d.entrada()) + campo("saidaIntervalo", d.saidaIntervalo())
                + campo("retornoIntervalo", d.retornoIntervalo()) + campo("saida", d.saida()) + "}";
    }

    private static String campo(String nome, LocalTime valor) {
        return valor == null ? "" : ",\"" + nome + "\":\"" + valor + "\"";
    }
}
