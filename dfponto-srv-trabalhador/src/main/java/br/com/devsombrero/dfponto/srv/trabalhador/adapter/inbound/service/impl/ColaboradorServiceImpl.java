package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.service.impl;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.service.ColaboradorService;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper.RetornoColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ColaboradorServiceImpl implements ColaboradorService {

    private final StartCadastroColaboradorUseCase startCadastroColaboradorUseCase;
    private final RegistrarDadosPessoaisColaboradorUseCase registrarDadosPessoaisColaboradorUseCase;
    private final RegistrarContatosColaboradorUseCase registrarContatosColaboradorUseCase;
    private final RegistrarEnderecoColaboradorUseCase registrarEnderecoColaboradorUseCase;
    private final RegistrarDocumentosColaboradorUseCase registrarDocumentosColaboradorUseCase;
    private final FinalizarCadastroColaboradorUseCase finalizarCadastroColaboradorUseCase;
    private final BuscarColaboradoresViaFiltrosUseCase buscarColaboradoresViaFiltrosUseCase;
    private final BuscarColaboradorPorIdUseCase buscarColaboradorPorIdUseCase;
    private final AtualizarColaboradorUseCase atualizarColaboradorUseCase;
    private final ApagarColaboradorUseCase apagarColaboradorUseCase;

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
        return RetornoColaboradorMapper.toResponse(buscarColaboradoresViaFiltrosUseCase.buscar(requisicao));
    }

    @Override
    public RetornoColaborador buscarPorId(String id) {
        return buscarColaboradorPorIdUseCase.buscarPorId(id);
    }

    @Override
    public RetornoColaborador atualizar(String id, RequisicaoAtualizacaoColaborador requisicao) {
        return atualizarColaboradorUseCase.atualizar(id, requisicao);
    }

    @Override
    public void apagar(String id) {
        apagarColaboradorUseCase.apagar(id);
    }
}
