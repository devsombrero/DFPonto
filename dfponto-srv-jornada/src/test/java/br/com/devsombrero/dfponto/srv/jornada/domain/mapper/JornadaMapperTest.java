package br.com.devsombrero.dfponto.srv.jornada.domain.mapper;

import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoDiaJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class JornadaMapperTest {

    @Test
    void deveConverterJornadaComCargas() {
        RetornoJornada retorno = JornadaMapper.toResponse(JornadaFixture.jornadaSalva());

        assertThat(retorno.id()).isEqualTo(JornadaFixture.ID);
        assertThat(retorno.descricao()).isEqualTo(JornadaFixture.DESCRICAO);
        assertThat(retorno.toleranciaMinutos()).isEqualTo(10);
        assertThat(retorno.cargaSemanalMinutos()).isEqualTo(2640);
        assertThat(retorno.dataCriacao()).isEqualTo(JornadaFixture.DATA);
        assertThat(retorno.dataAtualizacao()).isEqualTo(JornadaFixture.DATA);
        assertThat(retorno.dias()).hasSize(7).first().isEqualTo(new RetornoDiaJornada(DayOfWeek.MONDAY, false,
                LocalTime.of(8, 0), LocalTime.of(12, 0), LocalTime.of(13, 0), LocalTime.of(17, 0), 480));
        assertThat(retorno.dias().get(6)).isEqualTo(
                new RetornoDiaJornada(DayOfWeek.SUNDAY, true, null, null, null, null, 0));
    }

    @Test
    void construtorPrivadoDeveExistir() throws Exception {
        Constructor<JornadaMapper> construtor = JornadaMapper.class.getDeclaredConstructor();
        construtor.setAccessible(true);

        assertThat(construtor.newInstance()).isNotNull();
    }
}
