package br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala.EscalaDocument;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class EscalaDocumentTest {

    @Test
    void conversoesDevemPreservarCampos() {
        Escala escala = EscalaFixture.escalaSalva();
        assertThat(EscalaDocument.toDomain(EscalaDocument.fromDomain(escala))).isEqualTo(escala);
    }

    @Test
    void atualizarDeveManterIdVinculoEDatasDeAuditoria() {
        EscalaDocument document = EscalaDocument.fromDomain(EscalaFixture.escalaSalva());
        LocalDate fim = LocalDate.parse("2026-06-30");

        EscalaDocument atualizado = document.atualizar(new Escala(null, "outro", "jornada-2", EscalaFixture.INICIO, fim, null, null));

        assertThat(atualizado).isEqualTo(new EscalaDocument(EscalaFixture.ID, EscalaFixture.VINCULO_ID, "jornada-2",
                EscalaFixture.INICIO, fim, EscalaFixture.DATA, EscalaFixture.DATA));
    }
}
