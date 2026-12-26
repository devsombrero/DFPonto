package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento.AfastamentoDocument;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;

import static org.assertj.core.api.Assertions.assertThat;

class AfastamentoDocumentTest {

    @Test
    void conversoesDevemPreservarCampos() {
        Afastamento afastamento = AfastamentoFixture.afastamentoSalvo();
        assertThat(AfastamentoDocument.toDomain(AfastamentoDocument.fromDomain(afastamento))).isEqualTo(afastamento);
    }

    @Test
    void atualizarDeveManterIdVinculoEDatasDeAuditoria() {
        AfastamentoDocument document = AfastamentoDocument.fromDomain(AfastamentoFixture.afastamentoSalvo());
        Afastamento cancelado = AfastamentoFixture.cancelado(null, AfastamentoFixture.INICIO, AfastamentoFixture.FIM);

        AfastamentoDocument atualizado = document.atualizar(new Afastamento(null, "outro", cancelado.tipo(),
                cancelado.dataInicio(), cancelado.dataFim(), "A00", "Nova", cancelado.status(),
                cancelado.motivoCancelamento(), null, null));

        assertThat(atualizado).isEqualTo(new AfastamentoDocument(AfastamentoFixture.ID, AfastamentoFixture.VINCULO_ID,
                cancelado.tipo(), AfastamentoFixture.INICIO, AfastamentoFixture.FIM, "A00", "Nova",
                StatusAfastamento.CANCELADO, "Lançado errado", AfastamentoFixture.DATA, AfastamentoFixture.DATA));
    }
}
