package br.com.devsombrero.dfponto.srv.departamento.domain.event;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EventoTest {

    @Test
    void deDevePreencherEnvelopeComDataAtual() {
        LocalDateTime antes = LocalDateTime.now();

        Evento<String> evento = Evento.de(TipoEventoDepartamento.DEPARTAMENTO_CRIADO, "1", "dados");

        assertThat(evento.tipo()).isEqualTo("DEPARTAMENTO_CRIADO");
        assertThat(evento.id()).isEqualTo("1");
        assertThat(evento.dados()).isEqualTo("dados");
        assertThat(evento.ocorridoEm()).isAfterOrEqualTo(antes);
    }
}
