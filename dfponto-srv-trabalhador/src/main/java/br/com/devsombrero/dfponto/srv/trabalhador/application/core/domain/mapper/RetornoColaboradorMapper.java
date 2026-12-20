package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;

public final class RetornoColaboradorMapper {

    private RetornoColaboradorMapper() {
    }

    public static RetornoColaborador toResponse(final Colaborador colaborador) {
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
                colaborador.getStatus(),
                colaborador.getCreatedAt(),
                colaborador.getUpdatedAt()
        );
    }

    public static Paginado<RetornoColaborador> toResponse(final Paginado<Colaborador> paginado) {
        return new Paginado<>(
                paginado.getConteudo()
                        .stream()
                        .map(RetornoColaboradorMapper::toResponse)
                        .toList(),
                paginado.getPaginaAtual(),
                paginado.getTotalPaginas(),
                paginado.getTotalConteudo(),
                paginado.getTamanhoElementos()
        );
    }
}
