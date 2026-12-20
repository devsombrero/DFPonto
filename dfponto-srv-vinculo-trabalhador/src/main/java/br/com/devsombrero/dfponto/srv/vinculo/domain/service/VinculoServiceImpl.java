package br.com.devsombrero.dfponto.srv.vinculo.domain.service;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.ApagarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.AtualizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.BuscarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.BuscarVinculoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.CadastrarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.vinculo.DesligarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VinculoServiceImpl implements VinculoService {

    private final CadastrarVinculoInputPort cadastrarVinculoInputPort;
    private final BuscarVinculoInputPort buscarVinculoInputPort;
    private final BuscarVinculoPaginadoInputPort buscarVinculoPaginadoInputPort;
    private final AtualizarVinculoInputPort atualizarVinculoInputPort;
    private final DesligarVinculoInputPort desligarVinculoInputPort;
    private final ApagarVinculoInputPort apagarVinculoInputPort;

    @Override
    public Paginado<RetornoVinculo> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return buscarVinculoPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoVinculo cadastrar(Vinculo vinculo) {
        return cadastrarVinculoInputPort.cadastrar(vinculo);
    }

    @Override
    public RetornoVinculo buscarPorId(String id) {
        return buscarVinculoInputPort.buscarPorId(id);
    }

    @Override
    public List<RetornoVinculo> buscarPorTrabalhadorId(String trabalhadorId) {
        return buscarVinculoInputPort.buscarPorTrabalhadorId(trabalhadorId);
    }

    @Override
    public RetornoVinculo atualizar(String id, Vinculo vinculo) {
        return atualizarVinculoInputPort.atualizar(id, vinculo);
    }

    @Override
    public RetornoVinculo desligar(String id, LocalDate dataDemissao, String motivoDesligamento) {
        return desligarVinculoInputPort.desligar(id, dataDemissao, motivoDesligamento);
    }

    @Override
    public void apagar(String id) {
        apagarVinculoInputPort.apagar(id);
    }
}
