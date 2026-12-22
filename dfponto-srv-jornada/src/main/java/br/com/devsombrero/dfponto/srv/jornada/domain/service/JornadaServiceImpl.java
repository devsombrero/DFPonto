package br.com.devsombrero.dfponto.srv.jornada.domain.service;

import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.ApagarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.AtualizarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.BuscarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.BuscarJornadaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.jornada.application.port.in.jornada.CadastrarJornadaInputPort;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JornadaServiceImpl implements JornadaService {

    private final CadastrarJornadaInputPort cadastrarJornadaInputPort;
    private final BuscarJornadaInputPort buscarJornadaInputPort;
    private final BuscarJornadaPaginadoInputPort buscarJornadaPaginadoInputPort;
    private final AtualizarJornadaInputPort atualizarJornadaInputPort;
    private final ApagarJornadaInputPort apagarJornadaInputPort;

    @Override
    public Paginado<RetornoJornada> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return buscarJornadaPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoJornada cadastrar(Jornada jornada) {
        return cadastrarJornadaInputPort.cadastrar(jornada);
    }

    @Override
    public RetornoJornada buscarPorId(String id) {
        return buscarJornadaInputPort.buscarPorId(id);
    }

    @Override
    public RetornoJornada buscarPorDescricao(String descricao) {
        return buscarJornadaInputPort.buscarPorDescricao(descricao);
    }

    @Override
    public RetornoJornada atualizar(String id, Jornada jornada) {
        return atualizarJornadaInputPort.atualizar(id, jornada);
    }

    @Override
    public void apagar(String id) {
        apagarJornadaInputPort.apagar(id);
    }
}
