package br.com.devsombrero.dfponto.srv.apuracao.application.usecase.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.BuscarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao.ApuracaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.mapper.ApuracaoMapper;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class BuscarApuracaoUseCase implements BuscarApuracaoInputPort {

    static final LocalDate INICIO_PADRAO = LocalDate.of(1900, 1, 1);
    static final LocalDate FIM_PADRAO = LocalDate.of(3000, 1, 1);

    private final ApuracaoPersistenceOutputPort apuracaoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarApuracaoUseCase(
            final ApuracaoPersistenceOutputPort apuracaoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.apuracaoPersistenceOutputPort = apuracaoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoApuracao buscarPorId(String id) {
        return apuracaoPersistenceOutputPort.buscarPorId(id)
                .map(ApuracaoMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException("Apuração não encontrada: " + id));
    }

    @Override
    public RetornoApuracao buscarPorData(String vinculoId, LocalDate data) {
        return apuracaoPersistenceOutputPort.buscarPorVinculoEData(vinculoId, data)
                .map(ApuracaoMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException(
                        "Apuração não encontrada para o vínculo " + vinculoId + " em " + data));
    }

    @Override
    public Paginado<RetornoApuracao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    ) {
        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Busca de apurações recusada: paginação inválida");
            throw new RequisicaoInvalidaException("Parâmetros de paginação inválidos");
        }
        if (dataInicio != null && dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new RequisicaoInvalidaException("Data de fim não pode ser anterior à data de início");
        }
        return apuracaoPersistenceOutputPort.buscarPorPeriodo(
                vinculoId,
                dataInicio == null ? INICIO_PADRAO : dataInicio,
                dataFim == null ? FIM_PADRAO : dataFim,
                tamanhoPagina,
                paginaAtual
        ).map(ApuracaoMapper::toResponse);
    }
}
