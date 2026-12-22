package br.com.devsombrero.dfponto.srv.apuracao.support;

import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.mapper.ApuracaoMapper;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.CalculadoraApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.DiaJornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ApuracaoFixture {

    public static final String VINCULO_ID = "vinculo-1";
    public static final String JORNADA_ID = "jornada-1";
    public static final String ESCALA_ID = "escala-1";
    public static final LocalDate ADMISSAO = LocalDate.of(2026, 1, 5);
    public static final LocalDate DATA = LocalDate.of(2026, 1, 12);
    public static final LocalDateTime AGORA = LocalDateTime.of(2026, 1, 20, 12, 0);
    public static final LocalDate HOJE = AGORA.toLocalDate();
    public static final String ID = ApuracaoDiaria.idPara(VINCULO_ID, DATA);

    private ApuracaoFixture() {
    }

    public static List<LocalTime> horarios(String... valores) {
        return Arrays.stream(valores).map(LocalTime::parse).toList();
    }

    public static DiaJornadaReplica diaComercial(DayOfWeek dia) {
        return new DiaJornadaReplica(dia, false, LocalTime.of(8, 0), LocalTime.of(12, 0),
                LocalTime.of(13, 0), LocalTime.of(17, 0));
    }

    public static DiaJornadaReplica diaFolga(DayOfWeek dia) {
        return new DiaJornadaReplica(dia, true, null, null, null, null);
    }

    public static JornadaReplica jornada() {
        List<DiaJornadaReplica> dias = new ArrayList<>();
        for (DayOfWeek dia : DayOfWeek.values()) {
            dias.add(dia.getValue() <= 5 ? diaComercial(dia) : diaFolga(dia));
        }
        return new JornadaReplica(JORNADA_ID, 5, dias);
    }

    public static EscalaReplica escala() {
        return new EscalaReplica(ESCALA_ID, VINCULO_ID, JORNADA_ID, ADMISSAO, null);
    }

    public static VinculoReplica vinculo() {
        return new VinculoReplica(VINCULO_ID, ADMISSAO, null);
    }

    public static ApuracaoDiaria apuracao() {
        return CalculadoraApuracao.calcular(VINCULO_ID, DATA, diaComercial(DayOfWeek.MONDAY), 5,
                horarios("08:00", "12:00", "13:00", "17:00"), false, false, AGORA);
    }

    public static RetornoApuracao retornoApuracao() {
        return ApuracaoMapper.toResponse(apuracao());
    }
}
