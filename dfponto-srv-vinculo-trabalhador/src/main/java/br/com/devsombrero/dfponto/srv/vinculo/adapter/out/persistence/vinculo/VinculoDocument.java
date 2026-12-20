package br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Document("vinculos")
@CompoundIndex(name = "uk_vinculo_empresa_matricula", def = "{'empresaId': 1, 'matricula': 1}", unique = true)
@CompoundIndex(
        name = VinculoDocument.INDICE_VINCULO_ATIVO,
        def = "{'trabalhadorId': 1, 'empresaId': 1}",
        unique = true,
        partialFilter = "{'status': 'ATIVO'}"
)
public record VinculoDocument(
        @Id
        String id,
        String trabalhadorId,
        String empresaId,
        String cargoId,
        String departamentoId,
        String matricula,
        TipoContrato tipoContrato,
        LocalDate dataAdmissao,
        LocalDate dataFimPrevista,
        BigDecimal salario,
        Integer cargaHorariaSemanal,
        LocalDate dataDemissao,
        String motivoDesligamento,
        StatusVinculo status,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static final String INDICE_VINCULO_ATIVO = "uk_vinculo_trabalhador_empresa_ativo";

    public static VinculoDocument fromDomain(Vinculo vinculo) {
        return new VinculoDocument(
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

    public static Vinculo toDomain(VinculoDocument document) {
        return new Vinculo(
                document.id(),
                document.trabalhadorId(),
                document.empresaId(),
                document.cargoId(),
                document.departamentoId(),
                document.matricula(),
                document.tipoContrato(),
                document.dataAdmissao(),
                document.dataFimPrevista(),
                document.salario(),
                document.cargaHorariaSemanal(),
                document.dataDemissao(),
                document.motivoDesligamento(),
                document.status(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public VinculoDocument atualizar(Vinculo vinculo) {
        return new VinculoDocument(
                this.id,
                this.trabalhadorId,
                this.empresaId,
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
                this.dataCriacao,
                this.dataAtualizacao
        );
    }
}
