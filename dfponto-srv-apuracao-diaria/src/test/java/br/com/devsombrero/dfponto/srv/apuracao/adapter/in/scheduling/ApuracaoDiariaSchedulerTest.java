package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.scheduling;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.ZoneId;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApuracaoDiariaSchedulerTest {

    @Mock private CalcularApuracaoInputPort calcular;
    @Mock private LoggerOutputPort logger;

    @Test
    void deveApurarODiaAnteriorDeTodosOsVinculos() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(ApuracaoFixture.AGORA.atZone(zona).toInstant(), zona);
        when(calcular.calcularDia(ApuracaoFixture.HOJE.minusDays(1))).thenReturn(List.of(ApuracaoFixture.retornoApuracao()));

        new ApuracaoDiariaScheduler(calcular, clock, logger).apurarDiaAnterior();

        verify(logger).info(ApuracaoDiariaScheduler.class, "Apuração automática de 2026-01-19 concluída: 1 apurações");
    }
}
