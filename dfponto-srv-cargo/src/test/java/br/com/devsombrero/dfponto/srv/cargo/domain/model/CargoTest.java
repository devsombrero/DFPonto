package br.com.devsombrero.dfponto.srv.cargo.domain.model;

import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CargoTest {

    @Test
    void construtorDeCadastroDeveDeixarIdEDatasNulos() {
        Cargo cargo = CargoFixture.cargoNovo();

        assertThat(cargo.id()).isNull();
        assertThat(cargo.dataCriacao()).isNull();
        assertThat(cargo.dataAtualizacao()).isNull();
        assertThat(cargo.cbo()).isEqualTo(CargoFixture.CBO);
    }

    @Test
    void comStatusDeveAlterarSomenteOStatus() {
        Cargo salvo = CargoFixture.cargoSalvo();

        Cargo inativo = salvo.comStatus(StatusCargo.INATIVO);

        assertThat(inativo.status()).isEqualTo(StatusCargo.INATIVO);
        assertThat(inativo.comStatus(StatusCargo.ATIVO)).isEqualTo(salvo);
    }
}
