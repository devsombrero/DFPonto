package br.com.devsombrero.dfponto.srv.escala.domain.mapper;

import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.assertj.core.api.Assertions.assertThat;

class EscalaMapperTest {

    @Test
    void toResponseDeveCopiarCampos() {
        RetornoEscala retorno = EscalaMapper.toResponse(EscalaFixture.escala("1", EscalaFixture.INICIO, EscalaFixture.INICIO.plusDays(9)));

        assertThat(retorno).isEqualTo(new RetornoEscala("1", EscalaFixture.VINCULO_ID, EscalaFixture.JORNADA_ID,
                EscalaFixture.INICIO, EscalaFixture.INICIO.plusDays(9), EscalaFixture.DATA, EscalaFixture.DATA));
    }

    @Test
    void construtorPrivadoDeveExistir() throws Exception {
        Constructor<EscalaMapper> construtor = EscalaMapper.class.getDeclaredConstructor();
        construtor.setAccessible(true);
        assertThat(construtor.newInstance()).isNotNull();
    }
}
