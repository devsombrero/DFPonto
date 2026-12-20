package br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.referencia.ReferenciaDocument;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo.VinculoDocument;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VinculoDocumentTest {

    @Test
    void deveConverterIdaEVolta() {
        Vinculo vinculo = VinculoFixture.vinculoSalvo();
        assertThat(VinculoDocument.toDomain(VinculoDocument.fromDomain(vinculo))).isEqualTo(vinculo);
    }

    @Test
    void atualizarDeveManterIdentidadeTrabalhadorEmpresaEDatas() {
        VinculoDocument document = VinculoDocument.fromDomain(VinculoFixture.vinculoSalvo());
        Vinculo novo = new Vinculo("x", "outro", "outra", "c2", "d2", "M2", null, null, null, null, null,
                VinculoFixture.ADMISSAO, "Fim", null, null, null);

        VinculoDocument atualizado = document.atualizar(novo);

        assertThat(atualizado.id()).isEqualTo(VinculoFixture.ID);
        assertThat(atualizado.trabalhadorId()).isEqualTo(VinculoFixture.TRABALHADOR_ID);
        assertThat(atualizado.empresaId()).isEqualTo(VinculoFixture.EMPRESA_ID);
        assertThat(atualizado.dataCriacao()).isEqualTo(VinculoFixture.DATA);
        assertThat(atualizado.dataAtualizacao()).isEqualTo(VinculoFixture.DATA);
        assertThat(atualizado.cargoId()).isEqualTo("c2");
        assertThat(atualizado.motivoDesligamento()).isEqualTo("Fim");
    }

    @Test
    void referenciaDeveUsarChaveComposta() {
        Referencia referencia = new Referencia(TipoReferencia.CARGO, "1", "Analista", true);
        ReferenciaDocument document = ReferenciaDocument.fromDomain(referencia);
        assertThat(document.chave()).isEqualTo("CARGO:1");
        assertThat(document.toDomain()).isEqualTo(referencia);
    }
}
