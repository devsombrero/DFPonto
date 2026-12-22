package br.com.devsombrero.dfponto.srv.apuracao.domain.event;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EventoTest {

    @Test
    void deDevePreencherEnvelopeComDataAtual() {
        LocalDateTime antes = LocalDateTime.now();

        Evento<String> evento = Evento.de(TipoEventoApuracao.APURACAO_CALCULADA, "1", "dados");

        assertThat(evento.tipo()).isEqualTo("APURACAO_CALCULADA");
        assertThat(evento.id()).isEqualTo("1");
        assertThat(evento.dados()).isEqualTo("dados");
        assertThat(evento.ocorridoEm()).isAfterOrEqualTo(antes);
    }
}
