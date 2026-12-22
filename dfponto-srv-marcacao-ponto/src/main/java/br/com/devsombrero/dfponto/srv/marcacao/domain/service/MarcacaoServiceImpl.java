package br.com.devsombrero.dfponto.srv.marcacao.domain.service;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.BuscarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.DesconsiderarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.RegistrarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MarcacaoServiceImpl implements MarcacaoService {

    private final RegistrarMarcacaoInputPort registrarMarcacaoInputPort;
    private final BuscarMarcacaoInputPort buscarMarcacaoInputPort;
    private final DesconsiderarMarcacaoInputPort desconsiderarMarcacaoInputPort;

    @Override
    public RetornoMarcacao registrar(Marcacao marcacao) {
        return registrarMarcacaoInputPort.registrar(marcacao);
    }

    @Override
    public RetornoMarcacao buscarPorId(String id) {
        return buscarMarcacaoInputPort.buscarPorId(id);
    }

    @Override
    public Paginado<RetornoMarcacao> buscarPorVinculo(
            String vinculoId,
            LocalDate dataInicio,
            LocalDate dataFim,
            int tamanhoPagina,
            int paginaAtual
    ) {
        return buscarMarcacaoInputPort.buscarPorVinculo(vinculoId, dataInicio, dataFim, tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoMarcacao desconsiderar(String id, String justificativa) {
        return desconsiderarMarcacaoInputPort.desconsiderar(id, justificativa);
    }
}
