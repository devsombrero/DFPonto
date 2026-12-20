package br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento.DepartamentoDocument;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DepartamentoDocumentTest {

    @Test
    void fromDomainEToDomainDevemSerSimetricos() {
        Departamento departamento = DepartamentoFixture.departamentoSalvo();

        DepartamentoDocument document = DepartamentoDocument.fromDomain(departamento);

        assertThat(document.id()).isEqualTo(departamento.id());
        assertThat(DepartamentoDocument.toDomain(document)).isEqualTo(departamento);
    }

    @Test
    void atualizarDeveSubstituirApenasValoresPreenchidos() {
        DepartamentoDocument original = DepartamentoDocument.fromDomain(DepartamentoFixture.departamentoSalvo());
        Departamento alteracao = new Departamento("Recursos Humanos", null, "", "CC-200", StatusDepartamento.INATIVO);

        DepartamentoDocument atualizado = original.atualizar(alteracao);

        assertThat(atualizado.id()).isEqualTo(original.id());
        assertThat(atualizado.nome()).isEqualTo("Recursos Humanos");
        assertThat(atualizado.codigo()).isEqualTo(original.codigo());
        assertThat(atualizado.descricao()).isEqualTo(original.descricao());
        assertThat(atualizado.centroCusto()).isEqualTo("CC-200");
        assertThat(atualizado.status()).isEqualTo(StatusDepartamento.INATIVO);
        assertThat(atualizado.dataCriacao()).isEqualTo(original.dataCriacao());
        assertThat(atualizado.dataAtualizacao()).isEqualTo(original.dataAtualizacao());
    }

    @Test
    void atualizarSemCamposDeveManterOsAtuais() {
        DepartamentoDocument original = DepartamentoDocument.fromDomain(DepartamentoFixture.departamentoSalvo());

        assertThat(original.atualizar(new Departamento(null, null, null, null, null))).isEqualTo(original);
    }
}
