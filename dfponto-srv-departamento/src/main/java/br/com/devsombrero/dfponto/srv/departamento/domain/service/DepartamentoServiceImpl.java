package br.com.devsombrero.dfponto.srv.departamento.domain.service;

import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.ApagarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.AtualizarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.BuscarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.BuscarDepartamentoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.in.departamento.CadastrarDepartamentoInputPort;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DepartamentoServiceImpl implements DepartamentoService {

    private final CadastrarDepartamentoInputPort cadastrarDepartamentoInputPort;
    private final BuscarDepartamentoInputPort buscarDepartamentoInputPort;
    private final BuscarDepartamentoPaginadoInputPort buscarDepartamentoPaginadoInputPort;
    private final AtualizarDepartamentoInputPort atualizarDepartamentoInputPort;
    private final ApagarDepartamentoInputPort apagarDepartamentoInputPort;

    @Override
    public Paginado<RetornoDepartamento> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusDepartamento status) {
        return buscarDepartamentoPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual, status);
    }

    @Override
    public RetornoDepartamento cadastrar(Departamento departamento) {
        return cadastrarDepartamentoInputPort.cadastrar(departamento);
    }

    @Override
    public RetornoDepartamento buscarPorId(String id) {
        return buscarDepartamentoInputPort.buscarPorId(id);
    }

    @Override
    public RetornoDepartamento buscarPorCodigo(String codigo) {
        return buscarDepartamentoInputPort.buscarPorCodigo(codigo);
    }

    @Override
    public RetornoDepartamento atualizar(String id, Departamento departamento) {
        return atualizarDepartamentoInputPort.atualizar(id, departamento);
    }

    @Override
    public void apagar(String id) {
        apagarDepartamentoInputPort.apagar(id);
    }
}
