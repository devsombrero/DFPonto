package br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator;

import java.time.LocalDate;
import java.time.Period;

public enum TipoContrato {
    INDETERMINADO(null),
    DETERMINADO(Period.ofYears(2)),
    EXPERIENCIA(Period.ofDays(90)),
    INTERMITENTE(null),
    APRENDIZ(null);

    private final Period prazoMaximo;

    TipoContrato(Period prazoMaximo) {
        this.prazoMaximo = prazoMaximo;
    }

    public boolean exigeDataFim() {
        return prazoMaximo != null;
    }

    public LocalDate dataFimMaxima(LocalDate dataAdmissao) {
        return dataAdmissao.plus(prazoMaximo).minusDays(1);
    }
}
