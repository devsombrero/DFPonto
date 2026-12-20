package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.mapper;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;

public final class ColaboradorMapper {

    private ColaboradorMapper() {
    }

    public static ColaboradorEntity toEntity(
            final Colaborador colaborador
    ) {

        if (colaborador == null) {
            return null;
        }

        return new ColaboradorEntity(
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

    public static Colaborador toDomain(
            final ColaboradorEntity entity
    ) {

        if (entity == null) {
            return null;
        }

        Colaborador colaborador = new Colaborador();

        colaborador.setId(entity.id());
        colaborador.setTenantId(entity.tenantId());
        colaborador.setMatricula(entity.matricula());
        colaborador.setNome(entity.nome());
        colaborador.setNomeSocial(entity.nomeSocial());
        colaborador.setCpf(entity.cpf());
        colaborador.setRg(entity.rg());
        colaborador.setPisPasep(entity.pisPasep());
        colaborador.setDataNascimento(entity.dataNascimento());
        colaborador.setSexo(entity.sexo());
        colaborador.setEstadoCivil(entity.estadoCivil());
        colaborador.setNacionalidade(entity.nacionalidade());
        colaborador.setFiliacao(entity.filiacao());
        colaborador.setContatos(entity.contatos());
        colaborador.setEndereco(entity.endereco());
        colaborador.setDocumentos(entity.documentos());
        colaborador.setFotoPerfil(entity.fotoPerfil());
        colaborador.setStatus(entity.status());
        colaborador.setCreatedAt(entity.createdAt());
        colaborador.setUpdatedAt(entity.updatedAt());

        return colaborador;
    }
}