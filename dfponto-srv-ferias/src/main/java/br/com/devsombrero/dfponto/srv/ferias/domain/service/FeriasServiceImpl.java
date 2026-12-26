package br.com.devsombrero.dfponto.srv.ferias.domain.service;

import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.AtualizarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.BuscarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.BuscarFeriasPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.CadastrarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias.CancelarFeriasInputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeriasServiceImpl implements FeriasService {

    private final CadastrarFeriasInputPort cadastrarFeriasInputPort;
    private final BuscarFeriasInputPort buscarFeriasInputPort;
    private final BuscarFeriasPaginadoInputPort buscarFeriasPaginadoInputPort;
    private final AtualizarFeriasInputPort atualizarFeriasInputPort;
    private final CancelarFeriasInputPort cancelarFeriasInputPort;

    @Override
    public Paginado<RetornoFerias> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return buscarFeriasPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoFerias cadastrar(Ferias ferias) {
        return cadastrarFeriasInputPort.cadastrar(ferias);
    }

    @Override
    public RetornoFerias buscarPorId(String id) {
        return buscarFeriasInputPort.buscarPorId(id);
    }

    @Override
    public List<RetornoFerias> buscarPorVinculoId(String vinculoId) {
        return buscarFeriasInputPort.buscarPorVinculoId(vinculoId);
    }

    @Override
    public RetornoFerias atualizar(String id, Ferias ferias) {
        return atualizarFeriasInputPort.atualizar(id, ferias);
    }

    @Override
    public RetornoFerias cancelar(String id, String motivo) {
        return cancelarFeriasInputPort.cancelar(id, motivo);
    }
}
