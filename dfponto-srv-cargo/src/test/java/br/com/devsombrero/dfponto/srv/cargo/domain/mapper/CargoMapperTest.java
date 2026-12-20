package br.com.devsombrero.dfponto.srv.cargo.domain.mapper;

import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CargoMapperTest {

    @Test
    void toResponseDeveCopiarTodosOsCampos() {
        assertThat(CargoMapper.toResponse(CargoFixture.cargoSalvo()))
                .isEqualTo(CargoFixture.retornoCargo());
    }
}
