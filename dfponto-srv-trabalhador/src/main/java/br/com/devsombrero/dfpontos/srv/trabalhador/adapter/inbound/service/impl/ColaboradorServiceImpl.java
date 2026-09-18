package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.impl;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.ColaboradorService;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper.ColaboradorInboundMapper.toResponse;

@Service
public class ColaboradorServiceImpl implements ColaboradorService {

    @Autowired
    StartCadastroColaboradorUseCase startCadastroColaboradorUseCase;

    @Autowired
    RegistrarDadosPessoaisColaboradorUseCase registrarDadosPessoaisColaboradorUseCase;

    @Autowired
    RegistrarContatosColaboradorUseCase registrarContatosColaboradorUseCase;

    @Autowired
    RegistrarEnderecoColaboradorUseCase registrarEnderecoColaboradorUseCase;

    @Autowired
    RegistrarDocumentosColaboradorUseCase registrarDocumentosColaboradorUseCase;

    @Autowired
    FinalizarCadastroColaboradorUseCase finalizarCadastroColaboradorUseCase;

    @Autowired
    BuscarColaboradoresViaFiltrosUseCase buscarColaboradoresViaFiltrosUseCase;

    @Override
    public RetornoEtapaCadastro iniciarCadastro() {
        return startCadastroColaboradorUseCase.executar();
    }

    @Override
    public RetornoEtapaCadastro registrarDadosPessoais(RequisicaoDadosPessoais requisicao) {
        return registrarDadosPessoaisColaboradorUseCase.preencherDadosPessoais(requisicao);
    }

    @Override
    public RetornoEtapaCadastro registrarContato(RequisicaoContatos requisicao) {
        return registrarContatosColaboradorUseCase.preencherContatos(requisicao);
    }

    @Override
    public RetornoEtapaCadastro registrarEndereco(RequisicaoEndereco requisicao) {
        return registrarEnderecoColaboradorUseCase.preencherEndereco(requisicao);
    }

    @Override
    public RetornoEtapaCadastro registrarDocumentos(RequisicaoDocumentos requisicao) {
        return registrarDocumentosColaboradorUseCase.preencherDocumentos(requisicao);
    }

    @Override
    public RetornoEtapaCadastro finalizarCadastro(RequisicaoFinalizacaoCadastro requisicao) {
        return finalizarCadastroColaboradorUseCase.finalizarCadastro(requisicao);
    }

    @Override
    public Paginado<RetornoColaborador> buscarPorFiltros(RequisicaoFiltroColaborador requisicao) {
        return toResponse(buscarColaboradoresViaFiltrosUseCase.buscar(requisicao));
    }
}
