package br.com.devsombrero.dfponto.srv.bancohoras.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClockConfigTest {

    @Test
    void deveUsarRelogioDoSistema() {
        assertThat(new ClockConfig().clock()).isNotNull();
    }
}
