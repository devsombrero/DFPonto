package br.com.devsombrero.dfponto.srv.afastamento.domain.mapper;

import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.assertj.core.api.Assertions.assertThat;

class AfastamentoMapperTest {

    @Test
    void toResponseDeveCopiarCampos() {
        RetornoAfastamento retorno = AfastamentoMapper.toResponse(AfastamentoFixture.cancelado("1", AfastamentoFixture.INICIO, AfastamentoFixture.FIM));

        assertThat(retorno).isEqualTo(new RetornoAfastamento("1", AfastamentoFixture.VINCULO_ID, TipoAfastamento.ATESTADO_MEDICO,
                AfastamentoFixture.INICIO, AfastamentoFixture.FIM, "J11", "Gripe", StatusAfastamento.CANCELADO,
                "Lançado errado", AfastamentoFixture.DATA, AfastamentoFixture.DATA));
    }

    @Test
    void construtorPrivadoDeveExistir() throws Exception {
        Constructor<AfastamentoMapper> construtor = AfastamentoMapper.class.getDeclaredConstructor();
        construtor.setAccessible(true);
        assertThat(construtor.newInstance()).isNotNull();
    }
}
