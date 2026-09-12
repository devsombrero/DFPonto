package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public interface ColaboradorService {

    RetornoEtapaCadastro iniciarCadastro();

    RetornoEtapaCadastro registrarDadosPessoais(
            RequisicaoDadosPessoais requisicao
    );

    RetornoEtapaCadastro registrarContato(
            RequisicaoContatos requisicao
    );

    RetornoEtapaCadastro registrarEndereco(
            RequisicaoEndereco requisicao
    );

    RetornoEtapaCadastro registrarDocumentos(
            RequisicaoDocumentos requisicao
    );

    RetornoEtapaCadastro finalizarCadastro(
            RequisicaoFinalizacaoCadastro requisicao
    );
}