package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.scheduling;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class ApuracaoDiariaScheduler {

    private final CalcularApuracaoInputPort calcularApuracaoInputPort;
    private final Clock clock;
    private final LoggerOutputPort logger;

    public ApuracaoDiariaScheduler(
            final CalcularApuracaoInputPort calcularApuracaoInputPort,
            final Clock clock,
            final LoggerOutputPort logger
    ) {
        this.calcularApuracaoInputPort = calcularApuracaoInputPort;
        this.clock = clock;
        this.logger = logger;
    }

    @Scheduled(cron = "${dfponto.apuracao.cron}")
    public void apurarDiaAnterior() {
        LocalDate ontem = LocalDate.now(clock).minusDays(1);
        int total = calcularApuracaoInputPort.calcularDia(ontem).size();
        logger.info(getClass(), "Apuração automática de " + ontem + " concluída: " + total + " apurações");
    }
}
