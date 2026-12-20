package br.com.devsombrero.dfponto.srv.departamento.domain.mapper;

import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DepartamentoMapperTest {

    @Test
    void toResponseDeveCopiarTodosOsCampos() {
        assertThat(DepartamentoMapper.toResponse(DepartamentoFixture.departamentoSalvo()))
                .isEqualTo(DepartamentoFixture.retornoDepartamento());
    }
}
