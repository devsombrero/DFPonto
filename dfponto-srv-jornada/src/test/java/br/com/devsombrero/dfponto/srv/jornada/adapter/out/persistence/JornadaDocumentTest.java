package br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada.JornadaDocument;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JornadaDocumentTest {

    @Test
    void deveConverterNosDoisSentidosComDescricaoNormalizada() {
        JornadaDocument document = JornadaDocument.fromDomain(JornadaFixture.jornadaSalva());

        assertThat(document.descricaoNormalizada()).isEqualTo("comercial 44h");
        assertThat(JornadaDocument.toDomain(document)).isEqualTo(JornadaFixture.jornadaSalva());
        assertThat(JornadaDocument.normalizar("  Noturna ABC ")).isEqualTo("noturna abc");
    }

    @Test
    void atualizarDeveManterIdEDataDeCriacao() {
        JornadaDocument document = JornadaDocument.fromDomain(JornadaFixture.jornadaSalva());
        Jornada alterada = new Jornada("outro", " Noturna ", 5, JornadaFixture.semana(), null, null);

        JornadaDocument atualizado = document.atualizar(alterada);

        assertThat(atualizado.id()).isEqualTo(JornadaFixture.ID);
        assertThat(atualizado.descricao()).isEqualTo(" Noturna ");
        assertThat(atualizado.descricaoNormalizada()).isEqualTo("noturna");
        assertThat(atualizado.toleranciaMinutos()).isEqualTo(5);
        assertThat(atualizado.dataCriacao()).isEqualTo(JornadaFixture.DATA);
        assertThat(atualizado.dataAtualizacao()).isEqualTo(JornadaFixture.DATA);
    }
}
