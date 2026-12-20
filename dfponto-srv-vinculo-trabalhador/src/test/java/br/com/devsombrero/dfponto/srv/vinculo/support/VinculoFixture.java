package br.com.devsombrero.dfponto.srv.vinculo.support;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.mapper.VinculoMapper;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class VinculoFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a8";
    public static final String TRABALHADOR_ID = "trabalhador-1";
    public static final String EMPRESA_ID = "empresa-1";
    public static final String CARGO_ID = "cargo-1";
    public static final String DEPARTAMENTO_ID = "departamento-1";
    public static final String MATRICULA = "M0001";
    public static final LocalDate ADMISSAO = LocalDate.of(2026, 1, 5);
    public static final BigDecimal SALARIO = new BigDecimal("3500.00");
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private VinculoFixture() {
    }

    public static Vinculo vinculoNovo() {
        return new Vinculo(TRABALHADOR_ID, EMPRESA_ID, CARGO_ID, DEPARTAMENTO_ID, MATRICULA,
                TipoContrato.INDETERMINADO, ADMISSAO, null, SALARIO, 2640, null);
    }

    public static Vinculo vinculoSalvo() {
        return vinculoComStatus(StatusVinculo.ATIVO);
    }

    public static Vinculo vinculoComStatus(StatusVinculo status) {
        return new Vinculo(ID, TRABALHADOR_ID, EMPRESA_ID, CARGO_ID, DEPARTAMENTO_ID, MATRICULA,
                TipoContrato.INDETERMINADO, ADMISSAO, null, SALARIO, 2640, null, null, status, DATA, DATA);
    }

    public static Vinculo alteracao() {
        return new Vinculo(null, null, null, null, null, null, null, null, null, null, null);
    }

    public static RetornoVinculo retornoVinculo() {
        return VinculoMapper.toResponse(vinculoSalvo());
    }

    public static String jsonValido() {
        return json(TRABALHADOR_ID, MATRICULA);
    }

    public static String json(String trabalhadorId, String matricula) {
        return """
                {
                  "trabalhadorId": "%s",
                  "empresaId": "%s",
                  "cargoId": "%s",
                  "departamentoId": "%s",
                  "matricula": "%s",
                  "tipoContrato": "INDETERMINADO",
                  "dataAdmissao": "2026-01-05",
                  "salario": 3500.00,
                  "cargaHorariaSemanal": 2640
                }
                """.formatted(trabalhadorId, EMPRESA_ID, CARGO_ID, DEPARTAMENTO_ID, matricula);
    }
}
