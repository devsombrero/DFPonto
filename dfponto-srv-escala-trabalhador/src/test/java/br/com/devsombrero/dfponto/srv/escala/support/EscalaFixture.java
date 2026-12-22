package br.com.devsombrero.dfponto.srv.escala.support;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.mapper.EscalaMapper;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class EscalaFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a9";
    public static final String VINCULO_ID = "vinculo-1";
    public static final String JORNADA_ID = "jornada-1";
    public static final LocalDate INICIO = LocalDate.of(2026, 1, 5);
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private EscalaFixture() {
    }

    public static Escala escalaNova() {
        return new Escala(VINCULO_ID, JORNADA_ID, INICIO, null);
    }

    public static Escala escalaSalva() {
        return escala(ID, INICIO, null);
    }

    public static Escala escala(String id, LocalDate inicio, LocalDate fim) {
        return new Escala(id, VINCULO_ID, JORNADA_ID, inicio, fim, DATA, DATA);
    }

    public static Escala alteracao(String jornadaId, LocalDate inicio, LocalDate fim) {
        return new Escala(null, jornadaId, inicio, fim);
    }

    public static RetornoEscala retornoEscala() {
        return EscalaMapper.toResponse(escalaSalva());
    }

    public static String jsonValido() {
        return json(VINCULO_ID, JORNADA_ID, "2026-01-05");
    }

    public static String json(String vinculoId, String jornadaId, String dataInicio) {
        return """
                {
                  "vinculoId": "%s",
                  "jornadaId": "%s",
                  "dataInicio": "%s"
                }
                """.formatted(vinculoId, jornadaId, dataInicio);
    }
}
