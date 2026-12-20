package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.service;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;

public interface ColaboradorService {

    RetornoEtapaCadastro iniciarCadastro();

    RetornoEtapaCadastro registrarDadosPessoais(RequisicaoDadosPessoais requisicao);

    RetornoEtapaCadastro registrarContato(RequisicaoContatos requisicao);

    RetornoEtapaCadastro registrarEndereco(RequisicaoEndereco requisicao);

    RetornoEtapaCadastro registrarDocumentos(RequisicaoDocumentos requisicao);

    RetornoEtapaCadastro finalizarCadastro(RequisicaoFinalizacaoCadastro requisicao);

    Paginado<RetornoColaborador> buscarPorFiltros(RequisicaoFiltroColaborador requisicao);

    RetornoColaborador buscarPorId(String id);

    RetornoColaborador atualizar(String id, RequisicaoAtualizacaoColaborador requisicao);

    void apagar(String id);
}
