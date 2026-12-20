package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.mapper;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.AtualizacaoColaboradorRequest;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.ContatosRequest;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.DadosPessoaisRequest;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.DocumentosRequest;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.EnderecoRequest;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.FinalizacaoCadastroRequest;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.response.RetornoEtapaCadastroResponse;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoAtualizacaoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public final class ColaboradorInboundMapper {

    private ColaboradorInboundMapper() {
    }

    public static RetornoEtapaCadastroResponse toResponse(
            final RetornoEtapaCadastro response
    ) {
        return new RetornoEtapaCadastroResponse(
                response.cadastroId(),
                response.etapaCadastro()
        );
    }

    public static RequisicaoDadosPessoais toRequest(
            final DadosPessoaisRequest request
    ) {
        return new RequisicaoDadosPessoais(
                request.cadastroId(),
                request.tenantId(),
                request.nome(),
                request.nomeSocial(),
                request.cpf(),
                request.rg(),
                request.pisPasep(),
                request.dataNascimento(),
                request.sexo(),
                request.estadoCivil(),
                request.nacionalidade(),
                request.filiacao()
        );
    }

    public static RequisicaoContatos toRequest(
            final ContatosRequest request
    ) {
        return new RequisicaoContatos(
                request.cadastroId(),
                request.contatos()
        );
    }

    public static RequisicaoEndereco toRequest(
            final EnderecoRequest request
    ) {
        return new RequisicaoEndereco(
                request.cadastroId(),
                request.endereco()
        );
    }

    public static RequisicaoDocumentos toRequest(
            final DocumentosRequest request
    ) {
        return new RequisicaoDocumentos(
                request.cadastroId(),
                request.documentos()
        );
    }

    public static RequisicaoFinalizacaoCadastro toRequest(
            final FinalizacaoCadastroRequest request
    ) {
        return new RequisicaoFinalizacaoCadastro(
                request.cadastroId(),
                request.urlFoto()
        );
    }

    public static RequisicaoAtualizacaoColaborador toRequest(
            final AtualizacaoColaboradorRequest request
    ) {
        return new RequisicaoAtualizacaoColaborador(
                request.nome(),
                request.nomeSocial(),
                request.cpf(),
                request.rg(),
                request.pisPasep(),
                request.dataNascimento(),
                request.sexo(),
                request.estadoCivil(),
                request.nacionalidade(),
                request.filiacao(),
                request.contatos(),
                request.endereco(),
                request.documentos(),
                request.fotoPerfil(),
                request.status()
        );
    }
}
