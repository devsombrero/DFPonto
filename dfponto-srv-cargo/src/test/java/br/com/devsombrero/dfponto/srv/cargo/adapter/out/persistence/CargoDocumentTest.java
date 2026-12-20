package br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo.CargoDocument;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CargoDocumentTest {

    @Test
    void fromDomainEToDomainDevemSerSimetricos() {
        Cargo cargo = CargoFixture.cargoSalvo();

        CargoDocument document = CargoDocument.fromDomain(cargo);

        assertThat(document.id()).isEqualTo(cargo.id());
        assertThat(document.nomeNormalizado()).isEqualTo("analista de sistemas");
        assertThat(CargoDocument.toDomain(document)).isEqualTo(cargo);
    }

    @Test
    void normalizarDeveIgnorarCaixaEEspacos() {
        assertThat(CargoDocument.normalizar("  Analista DE Sistemas ")).isEqualTo("analista de sistemas");
        assertThat(CargoDocument.normalizar(null)).isNull();
    }

    @Test
    void atualizarDeveSubstituirApenasValoresPreenchidos() {
        CargoDocument original = CargoDocument.fromDomain(CargoFixture.cargoSalvo());
        Cargo alteracao = new Cargo("Analista Sênior", null, "", "Sênior", StatusCargo.INATIVO);

        CargoDocument atualizado = original.atualizar(alteracao);

        assertThat(atualizado.id()).isEqualTo(original.id());
        assertThat(atualizado.nome()).isEqualTo("Analista Sênior");
        assertThat(atualizado.nomeNormalizado()).isEqualTo("analista sênior");
        assertThat(atualizado.cbo()).isEqualTo(original.cbo());
        assertThat(atualizado.descricao()).isEqualTo(original.descricao());
        assertThat(atualizado.nivel()).isEqualTo("Sênior");
        assertThat(atualizado.status()).isEqualTo(StatusCargo.INATIVO);
        assertThat(atualizado.dataCriacao()).isEqualTo(original.dataCriacao());
        assertThat(atualizado.dataAtualizacao()).isEqualTo(original.dataAtualizacao());
    }

    @Test
    void atualizarSemCamposDeveManterOsAtuais() {
        CargoDocument original = CargoDocument.fromDomain(CargoFixture.cargoSalvo());

        assertThat(original.atualizar(new Cargo(null, null, null, null, null))).isEqualTo(original);
    }
}
