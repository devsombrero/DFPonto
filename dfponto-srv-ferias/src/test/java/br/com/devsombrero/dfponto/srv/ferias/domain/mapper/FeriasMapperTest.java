package br.com.devsombrero.dfponto.srv.ferias.domain.mapper;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FeriasMapperTest {

    @Test
    void toResponseDeveCopiarCamposECalcularDatas() {
        RetornoFerias retorno = FeriasMapper.toResponse(FeriasFixture.canceladas("1", FeriasFixture.INICIO, 20));

        assertThat(retorno).isEqualTo(new RetornoFerias("1", FeriasFixture.VINCULO_ID, FeriasFixture.AQUISITIVO,
                LocalDate.parse("2026-01-01"), FeriasFixture.INICIO, FeriasFixture.FIM, 20, 0, "Verão",
                StatusFerias.CANCELADA, "Lançado errado", FeriasFixture.DATA, FeriasFixture.DATA));
    }

    @Test
    void construtorPrivadoDeveExistir() throws Exception {
        Constructor<FeriasMapper> construtor = FeriasMapper.class.getDeclaredConstructor();
        construtor.setAccessible(true);
        assertThat(construtor.newInstance()).isNotNull();
    }
}
