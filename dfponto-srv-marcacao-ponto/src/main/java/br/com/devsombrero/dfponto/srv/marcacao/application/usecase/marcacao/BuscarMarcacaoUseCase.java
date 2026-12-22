package br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.BuscarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao.MarcacaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.mapper.MarcacaoMapper;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class BuscarMarcacaoUseCase implements BuscarMarcacaoInputPort {

    static final LocalDateTime INICIO_PADRAO = LocalDate.of(1900, 1, 1).atStartOfDay();
    static final LocalDateTime FIM_PADRAO = LocalDate.of(3000, 1, 1).atStartOfDay();

    private final MarcacaoPersistenceOutputPort marcacaoPersistenceOutputPort;
    private final LoggerOutputPort logger;

    public BuscarMarcacaoUseCase(
            final MarcacaoPersistenceOutputPort marcacaoPersistenceOutputPort,
            final LoggerOutputPort logger
    ) {
        this.marcacaoPersistenceOutputPort = marcacaoPersistenceOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoMarcacao buscarPorId(String id) {
        return marcacaoPersistenceOutputPort.buscarPorId(id)
                .map(MarcacaoMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException("Marcação não encontrada: " + id));
    }

    @Override
    public Paginado<RetornoMarcacao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    ) {
        if (tamanhoPagina <= 0 || paginaAtual < 0) {
            logger.warn(getClass(), "Busca de marcações recusada: paginação inválida");
            throw new RequisicaoInvalidaException("Parâmetros de paginação inválidos");
        }
        if (dataInicio != null && dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new RequisicaoInvalidaException("Data de fim não pode ser anterior à data de início");
        }
        LocalDateTime inicio = dataInicio == null ? INICIO_PADRAO : dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim == null ? FIM_PADRAO : dataFim.plusDays(1).atStartOfDay();
        return marcacaoPersistenceOutputPort.buscarPorPeriodo(vinculoId, inicio, fim, tamanhoPagina, paginaAtual)
                .map(MarcacaoMapper::toResponse);
    }
}
