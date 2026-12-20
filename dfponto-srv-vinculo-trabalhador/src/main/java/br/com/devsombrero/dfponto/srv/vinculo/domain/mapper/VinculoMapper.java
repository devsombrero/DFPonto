package br.com.devsombrero.dfponto.srv.vinculo.domain.mapper;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;

public final class VinculoMapper {

    private VinculoMapper() {
    }

    public static RetornoVinculo toResponse(Vinculo vinculo) {
        return new RetornoVinculo(
                vinculo.id(),
                vinculo.trabalhadorId(),
                vinculo.empresaId(),
                vinculo.cargoId(),
                vinculo.departamentoId(),
                vinculo.matricula(),
                vinculo.tipoContrato(),
                vinculo.dataAdmissao(),
                vinculo.dataFimPrevista(),
                vinculo.salario(),
                vinculo.cargaHorariaSemanal(),
                vinculo.dataDemissao(),
                vinculo.motivoDesligamento(),
                vinculo.status(),
                vinculo.dataCriacao(),
                vinculo.dataAtualizacao()
        );
    }
}
