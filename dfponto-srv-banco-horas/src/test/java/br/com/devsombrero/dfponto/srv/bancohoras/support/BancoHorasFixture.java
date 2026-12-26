package br.com.devsombrero.dfponto.srv.bancohoras.support;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.OrigemLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper.LancamentoMapper;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public final class BancoHorasFixture {

    public static final String ID = "lancamento-1";
    public static final String VINCULO_ID = "vinculo-1";
    public static final String APURACAO_ID = "vinculo-1_2026-01-12";
    public static final String ID_AUTOMATICO = "apuracao_" + APURACAO_ID;
    public static final LocalDate DATA = LocalDate.of(2026, 1, 12);
    public static final LocalDateTime AGORA = LocalDateTime.of(2026, 1, 20, 10, 0);
    public static final LocalDate HOJE = AGORA.toLocalDate();

    private BancoHorasFixture() {
    }

    public static Clock clock() {
        ZoneId zona = ZoneId.systemDefault();
        return Clock.fixed(AGORA.atZone(zona).toInstant(), zona);
    }

    public static VinculoReplica vinculo() {
        return new VinculoReplica(VINCULO_ID, true);
    }

    public static Lancamento manual() {
        return new Lancamento(ID, VINCULO_ID, DATA, TipoLancamento.AJUSTE, 60, OrigemLancamento.MANUAL,
                null, "Ajuste de horas", AGORA);
    }

    public static Lancamento automatico() {
        return Lancamento.automatico(APURACAO_ID, VINCULO_ID, DATA, 30, AGORA);
    }

    public static RetornoLancamento retornoManual() {
        return LancamentoMapper.toResponse(manual());
    }
}
