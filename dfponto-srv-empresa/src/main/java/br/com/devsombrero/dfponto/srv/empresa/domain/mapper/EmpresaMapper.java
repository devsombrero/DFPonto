package br.com.devsombrero.dfponto.srv.empresa.domain.mapper;

import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;

public final class EmpresaMapper {

    private EmpresaMapper() {
    }

    public static RetornoEmpresa toResponse(Empresa empresa) {
        return new RetornoEmpresa(
                empresa.id(),
                empresa.razaoSocial(),
                empresa.nomeFantasia(),
                empresa.cnpj(),
                empresa.inscricaoEstadual(),
                empresa.email(),
                empresa.telefone(),
                empresa.endereco(),
                empresa.status(),
                empresa.dataCriacao(),
                empresa.dataAtualizacao()
        );
    }
}
