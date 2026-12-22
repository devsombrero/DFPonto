package br.com.devsombrero.dfponto.srv.escala.domain.service;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.ApagarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.AtualizarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.BuscarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.BuscarEscalaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.in.escala.CadastrarEscalaInputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EscalaServiceImpl implements EscalaService {

    private final CadastrarEscalaInputPort cadastrarEscalaInputPort;
    private final BuscarEscalaInputPort buscarEscalaInputPort;
    private final BuscarEscalaPaginadoInputPort buscarEscalaPaginadoInputPort;
    private final AtualizarEscalaInputPort atualizarEscalaInputPort;
    private final ApagarEscalaInputPort apagarEscalaInputPort;

    @Override
    public Paginado<RetornoEscala> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return buscarEscalaPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoEscala cadastrar(Escala escala) {
        return cadastrarEscalaInputPort.cadastrar(escala);
    }

    @Override
    public RetornoEscala buscarPorId(String id) {
        return buscarEscalaInputPort.buscarPorId(id);
    }

    @Override
    public List<RetornoEscala> buscarPorVinculoId(String vinculoId) {
        return buscarEscalaInputPort.buscarPorVinculoId(vinculoId);
    }

    @Override
    public RetornoEscala buscarVigente(String vinculoId, LocalDate data) {
        return buscarEscalaInputPort.buscarVigente(vinculoId, data);
    }

    @Override
    public RetornoEscala atualizar(String id, Escala escala) {
        return atualizarEscalaInputPort.atualizar(id, escala);
    }

    @Override
    public void apagar(String id) {
        apagarEscalaInputPort.apagar(id);
    }
}
