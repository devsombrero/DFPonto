package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.mapper;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity.CadastroColaboradorEntity;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;

public final class CadastroColaboradorMapper {

    private CadastroColaboradorMapper() {
    }

    public static CadastroColaboradorEntity toEntity(
            CadastroColaborador domain
    ) {

        return new CadastroColaboradorEntity(
                domain.getId(),
                domain.getTenantId(),
                domain.getEtapaAtual(),
                domain.getStatus(),
                ColaboradorMapper.toEntity(
                        domain.getColaborador()
                ),
                domain.getCriadoEm(),
                domain.getAtualizadoEm()
        );
    }

    public static CadastroColaborador toDomain(
            CadastroColaboradorEntity entity
    ) {

        CadastroColaborador domain =
                new CadastroColaborador();

        domain.setId(entity.id());
        domain.setTenantId(entity.tenantId());
        domain.setEtapaAtual(entity.etapaAtual());
        domain.setStatus(entity.status());
        domain.setColaborador(
                ColaboradorMapper.toDomain(
                        entity.colaborador()
                )
        );
        domain.setCriadoEm(entity.criadoEm());
        domain.setAtualizadoEm(entity.atualizadoEm());

        return domain;
    }
}