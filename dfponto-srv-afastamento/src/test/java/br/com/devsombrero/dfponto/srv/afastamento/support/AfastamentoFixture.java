package br.com.devsombrero.dfponto.srv.afastamento.support;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.mapper.AfastamentoMapper;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class AfastamentoFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a9";
    public static final String VINCULO_ID = "vinculo-1";
    public static final LocalDate INICIO = LocalDate.of(2026, 1, 5);
    public static final LocalDate FIM = LocalDate.of(2026, 1, 7);
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private AfastamentoFixture() {
    }

    public static Afastamento afastamentoNovo() {
        return new Afastamento(VINCULO_ID, TipoAfastamento.ATESTADO_MEDICO, INICIO, FIM, "J11", "Gripe");
    }

    public static Afastamento afastamentoSalvo() {
        return afastamento(ID, TipoAfastamento.ATESTADO_MEDICO, INICIO, FIM);
    }

    public static Afastamento afastamento(String id, TipoAfastamento tipo, LocalDate inicio, LocalDate fim) {
        return new Afastamento(id, VINCULO_ID, tipo, inicio, fim, "J11", "Gripe",
                StatusAfastamento.ATIVO, null, DATA, DATA);
    }

    public static Afastamento cancelado(String id, LocalDate inicio, LocalDate fim) {
        return afastamento(id, TipoAfastamento.ATESTADO_MEDICO, inicio, fim).cancelar("Lançado errado");
    }

    public static Afastamento alteracao(TipoAfastamento tipo, LocalDate inicio, LocalDate fim) {
        return new Afastamento(null, tipo, inicio, fim, null, null);
    }

    public static RetornoAfastamento retornoAfastamento() {
        return AfastamentoMapper.toResponse(afastamentoSalvo());
    }

    public static String jsonValido() {
        return json(VINCULO_ID, "ATESTADO_MEDICO", "2026-01-05", "2026-01-07", "J11");
    }

    public static String json(String vinculoId, String tipo, String dataInicio, String dataFim, String cid) {
        return """
                {
                  "vinculoId": "%s",
                  "tipo": "%s",
                  "dataInicio": "%s",
                  "dataFim": "%s",
                  "cid": "%s",
                  "observacao": "Gripe"
                }
                """.formatted(vinculoId, tipo, dataInicio, dataFim, cid);
    }
}
