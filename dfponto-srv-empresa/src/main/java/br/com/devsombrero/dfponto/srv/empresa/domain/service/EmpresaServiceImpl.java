package br.com.devsombrero.dfponto.srv.empresa.domain.service;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.ApagarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.AtualizarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.BuscarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.BuscarEmpresaPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.CadastrarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmpresaServiceImpl implements EmpresaService {

    private final CadastrarEmpresaInputPort cadastrarEmpresaInputPort;
    private final BuscarEmpresaInputPort buscarEmpresaInputPort;
    private final BuscarEmpresaPaginadoInputPort buscarEmpresaPaginadoInputPort;
    private final AtualizarEmpresaInputPort atualizarEmpresaInputPort;
    private final ApagarEmpresaInputPort apagarEmpresaInputPort;

    @Override
    public Paginado<RetornoEmpresa> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return buscarEmpresaPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoEmpresa cadastrar(Empresa empresa) {
        return cadastrarEmpresaInputPort.cadastrar(empresa);
    }

    @Override
    public RetornoEmpresa buscarPorId(String id) {
        return buscarEmpresaInputPort.buscarPorId(id);
    }

    @Override
    public RetornoEmpresa buscarPorCnpj(String cnpj) {
        return buscarEmpresaInputPort.buscarPorCnpj(cnpj);
    }

    @Override
    public RetornoEmpresa atualizar(String id, Empresa empresa) {
        return atualizarEmpresaInputPort.atualizar(id, empresa);
    }

    @Override
    public void apagar(String id) {
        apagarEmpresaInputPort.apagar(id);
    }
}
