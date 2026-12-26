package br.com.devsombrero.dfponto.srv.ferias.support;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.mapper.FeriasMapper;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class FeriasFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a9";
    public static final String VINCULO_ID = "vinculo-1";
    public static final LocalDate AQUISITIVO = LocalDate.of(2025, 1, 2);
    public static final LocalDate INICIO = LocalDate.of(2026, 1, 5);
    public static final LocalDate FIM = LocalDate.of(2026, 1, 24);
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private FeriasFixture() {
    }

    public static Ferias feriasNovas() {
        return new Ferias(VINCULO_ID, AQUISITIVO, INICIO, 20, 10, "Verão");
    }

    public static Ferias feriasSalvas() {
        return ferias(ID, INICIO, 20, 10);
    }

    public static Ferias ferias(String id, LocalDate inicio, int dias, int abono) {
        return new Ferias(id, VINCULO_ID, AQUISITIVO, inicio, dias, abono, "Verão",
                StatusFerias.PROGRAMADA, null, DATA, DATA);
    }

    public static Ferias canceladas(String id, LocalDate inicio, int dias) {
        return ferias(id, inicio, dias, 0).cancelar("Lançado errado");
    }

    public static Ferias alteracao(LocalDate inicio, Integer dias, Integer abono) {
        return new Ferias(null, null, inicio, dias, abono, null);
    }

    public static RetornoFerias retornoFerias() {
        return FeriasMapper.toResponse(feriasSalvas());
    }

    public static String jsonValido() {
        return json(VINCULO_ID, "2025-01-02", "2026-01-05", 20, 10);
    }

    public static String json(String vinculoId, String aquisitivo, String dataInicio, int dias, int abono) {
        return """
                {
                  "vinculoId": "%s",
                  "periodoAquisitivoInicio": "%s",
                  "dataInicio": "%s",
                  "dias": %d,
                  "diasAbono": %d,
                  "observacao": "Verão"
                }
                """.formatted(vinculoId, aquisitivo, dataInicio, dias, abono);
    }
}
