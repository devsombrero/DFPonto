package br.com.devsombrero.dfponto.srv.empresa.domain.mapper;

import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmpresaMapperTest {

    @Test
    void toResponseDeveCopiarTodosOsCampos() {
        assertThat(EmpresaMapper.toResponse(EmpresaFixture.empresaSalva()))
                .isEqualTo(EmpresaFixture.retornoEmpresa());
    }
}
