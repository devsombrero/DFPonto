package br.com.devsombrero.dfponto.srv.afastamento.domain.service;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.AtualizarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.BuscarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.BuscarAfastamentoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.CadastrarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.afastamento.CancelarAfastamentoInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AfastamentoServiceImpl implements AfastamentoService {

    private final CadastrarAfastamentoInputPort cadastrarAfastamentoInputPort;
    private final BuscarAfastamentoInputPort buscarAfastamentoInputPort;
    private final BuscarAfastamentoPaginadoInputPort buscarAfastamentoPaginadoInputPort;
    private final AtualizarAfastamentoInputPort atualizarAfastamentoInputPort;
    private final CancelarAfastamentoInputPort cancelarAfastamentoInputPort;

    @Override
    public Paginado<RetornoAfastamento> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return buscarAfastamentoPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoAfastamento cadastrar(Afastamento afastamento) {
        return cadastrarAfastamentoInputPort.cadastrar(afastamento);
    }

    @Override
    public RetornoAfastamento buscarPorId(String id) {
        return buscarAfastamentoInputPort.buscarPorId(id);
    }

    @Override
    public List<RetornoAfastamento> buscarPorVinculoId(String vinculoId) {
        return buscarAfastamentoInputPort.buscarPorVinculoId(vinculoId);
    }

    @Override
    public RetornoAfastamento atualizar(String id, Afastamento afastamento) {
        return atualizarAfastamentoInputPort.atualizar(id, afastamento);
    }

    @Override
    public RetornoAfastamento cancelar(String id, String motivo) {
        return cancelarAfastamentoInputPort.cancelar(id, motivo);
    }
}
