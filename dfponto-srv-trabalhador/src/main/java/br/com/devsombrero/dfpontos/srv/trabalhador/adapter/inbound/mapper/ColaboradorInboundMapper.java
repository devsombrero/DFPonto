package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.ContatosRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.DadosPessoaisRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.DocumentosRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.EnderecoRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.FinalizacaoCadastroRequest;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoEtapaCadastroResponse;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;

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

    public static RetornoColaborador toResponse(
            final Colaborador colaborador
    ) {

        return new RetornoColaborador(
                colaborador.getId(),
                colaborador.getTenantId(),
                colaborador.getMatricula(),
                colaborador.getNome(),
                colaborador.getNomeSocial(),
                colaborador.getCpf(),
                colaborador.getRg(),
                colaborador.getPisPasep(),
                colaborador.getDataNascimento(),
                colaborador.getSexo(),
                colaborador.getEstadoCivil(),
                colaborador.getNacionalidade(),
                colaborador.getFiliacao(),
                colaborador.getContatos(),
                colaborador.getEndereco(),
                colaborador.getDocumentos(),
                colaborador.getFotoPerfil(),
                colaborador.getCreatedAt(),
                colaborador.getUpdatedAt()
        );
    }

    public static Paginado<RetornoColaborador> toResponse(
            final Paginado<Colaborador> paginado
    ) {

        return new Paginado<>(
                paginado.getConteudo()
                        .stream()
                        .map(ColaboradorInboundMapper::toResponse)
                        .toList(),
                paginado.getPaginaAtual(),
                paginado.getTotalPaginas(),
                paginado.getTotalConteudo(),
                paginado.getTamanhoElementos()
        );
    }
}