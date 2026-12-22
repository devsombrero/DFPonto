package br.com.devsombrero.dfponto.srv.marcacao.support;

import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.mapper.MarcacaoMapper;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class MarcacaoFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a9";
    public static final String VINCULO_ID = "vinculo-1";
    public static final LocalDateTime DATA_HORA = LocalDateTime.of(2026, 1, 10, 8, 30);
    public static final LocalDateTime AGORA = LocalDateTime.of(2026, 1, 10, 12, 0);
    public static final LocalDate ADMISSAO = LocalDate.of(2026, 1, 5);
    public static final LocalDateTime REGISTRO = LocalDateTime.of(2026, 1, 10, 8, 30, 5);

    private MarcacaoFixture() {
    }

    public static Marcacao marcacaoNova() {
        return new Marcacao(VINCULO_ID, DATA_HORA, OrigemMarcacao.REP, null);
    }

    public static Marcacao marcacaoSalva() {
        return new Marcacao(ID, VINCULO_ID, DATA_HORA, OrigemMarcacao.REP, 1L, StatusMarcacao.VALIDA,
                null, null, REGISTRO);
    }

    public static RetornoMarcacao retornoMarcacao() {
        return MarcacaoMapper.toResponse(marcacaoSalva());
    }

    public static VinculoReplica vinculoAtivo() {
        return new VinculoReplica(VINCULO_ID, "M1", ADMISSAO, true);
    }

    public static String jsonValido() {
        return json(VINCULO_ID, "2026-01-10T08:30:00", "REP");
    }

    public static String json(String vinculoId, String dataHora, String origem) {
        return "{\"vinculoId\": \"" + vinculoId + "\", \"dataHora\": \"" + dataHora
                + "\", \"origem\": \"" + origem + "\"}";
    }
}
