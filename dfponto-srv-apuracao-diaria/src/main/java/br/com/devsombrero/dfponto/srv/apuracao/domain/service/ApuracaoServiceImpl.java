package br.com.devsombrero.dfponto.srv.apuracao.domain.service;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.BuscarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.ReprocessarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApuracaoServiceImpl implements ApuracaoService {

    private final BuscarApuracaoInputPort buscarApuracaoInputPort;
    private final ReprocessarApuracaoInputPort reprocessarApuracaoInputPort;

    @Override
    public RetornoApuracao buscarPorId(String id) {
        return buscarApuracaoInputPort.buscarPorId(id);
    }

    @Override
    public RetornoApuracao buscarPorData(String vinculoId, LocalDate data) {
        return buscarApuracaoInputPort.buscarPorData(vinculoId, data);
    }

    @Override
    public Paginado<RetornoApuracao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    ) {
        return buscarApuracaoInputPort.buscarPorVinculo(vinculoId, dataInicio, dataFim, tamanhoPagina, paginaAtual);
    }

    @Override
    public List<RetornoApuracao> reprocessar(String vinculoId, LocalDate dataInicio, LocalDate dataFim) {
        return reprocessarApuracaoInputPort.reprocessar(vinculoId, dataInicio, dataFim);
    }
}
