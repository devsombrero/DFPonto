package br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias.FeriasDocument;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FeriasDocumentTest {

    @Test
    void conversoesDevemPreservarCampos() {
        Ferias ferias = FeriasFixture.feriasSalvas();
        assertThat(FeriasDocument.toDomain(FeriasDocument.fromDomain(ferias))).isEqualTo(ferias);
    }

    @Test
    void atualizarDeveManterIdVinculoEDatasDeAuditoria() {
        FeriasDocument document = FeriasDocument.fromDomain(FeriasFixture.feriasSalvas());
        LocalDate aquisitivo = LocalDate.parse("2026-01-02");
        LocalDate inicio = LocalDate.parse("2027-02-01");

        FeriasDocument atualizado = document.atualizar(new Ferias(null, "outro", aquisitivo, inicio, 15, 5,
                "Inverno", StatusFerias.CANCELADA, "Erro", null, null));

        assertThat(atualizado).isEqualTo(new FeriasDocument(FeriasFixture.ID, FeriasFixture.VINCULO_ID, aquisitivo,
                inicio, 15, 5, "Inverno", StatusFerias.CANCELADA, "Erro", FeriasFixture.DATA, FeriasFixture.DATA));
    }
}
