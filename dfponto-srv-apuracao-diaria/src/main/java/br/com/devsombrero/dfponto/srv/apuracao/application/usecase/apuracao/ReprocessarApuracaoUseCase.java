package br.com.devsombrero.dfponto.srv.apuracao.application.usecase.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.ReprocessarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.RequisicaoInvalidaException;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ReprocessarApuracaoUseCase implements ReprocessarApuracaoInputPort {

    static final int MAXIMO_DIAS = 62;

    private final CalcularApuracaoInputPort calcularApuracaoInputPort;
    private final ReplicaPersistenceOutputPort replicas;
    private final Clock clock;
    private final LoggerOutputPort logger;

    public ReprocessarApuracaoUseCase(
            final CalcularApuracaoInputPort calcularApuracaoInputPort,
            final ReplicaPersistenceOutputPort replicas,
            final Clock clock,
            final LoggerOutputPort logger
    ) {
        this.calcularApuracaoInputPort = calcularApuracaoInputPort;
        this.replicas = replicas;
        this.clock = clock;
        this.logger = logger;
    }

    @Override
    public List<RetornoApuracao> reprocessar(String vinculoId, LocalDate dataInicio, LocalDate dataFim) {
        logger.info(getClass(), "Iniciando reprocessamento do vínculo: " + vinculoId);
        if (vinculoId == null || dataInicio == null || dataFim == null) {
            throw new RequisicaoInvalidaException("Vínculo e período são obrigatórios");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new EntidadeUnprocessableException("Data de fim não pode ser anterior à data de início");
        }
        if (ChronoUnit.DAYS.between(dataInicio, dataFim) + 1 > MAXIMO_DIAS) {
            throw new EntidadeUnprocessableException(
                    "O período de reprocessamento deve ter no máximo " + MAXIMO_DIAS + " dias");
        }
        if (dataFim.isAfter(LocalDate.now(clock))) {
            throw new EntidadeUnprocessableException("Não é possível reprocessar datas futuras");
        }
        if (replicas.buscarVinculo(vinculoId).isEmpty()) {
            throw new EntidadeUnprocessableException("Vínculo não encontrado: " + vinculoId);
        }
        List<RetornoApuracao> apuracoes = calcularApuracaoInputPort.calcularPeriodo(vinculoId, dataInicio, dataFim);
        logger.info(getClass(), "Reprocessamento concluído: " + apuracoes.size() + " dia(s) apurado(s)");
        return apuracoes;
    }
}
