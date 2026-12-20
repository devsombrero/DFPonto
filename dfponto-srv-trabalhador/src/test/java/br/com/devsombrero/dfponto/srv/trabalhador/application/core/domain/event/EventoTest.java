package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EventoTest {

    @Test
    void deDevePreencherEnvelopeComDataAtual() {
        LocalDateTime antes = LocalDateTime.now();

        Evento<String> evento = Evento.de(TipoEventoTrabalhador.TRABALHADOR_CRIADO, "1", "dados");

        assertThat(evento.tipo()).isEqualTo("TRABALHADOR_CRIADO");
        assertThat(evento.id()).isEqualTo("1");
        assertThat(evento.dados()).isEqualTo("dados");
        assertThat(evento.ocorridoEm()).isAfterOrEqualTo(antes);
    }
}
