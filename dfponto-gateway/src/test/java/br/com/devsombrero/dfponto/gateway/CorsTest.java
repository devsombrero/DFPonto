package br.com.devsombrero.dfponto.gateway;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CorsTest {

    @Value("${local.server.port}")
    private int porta;

    private WebTestClient cliente;

    @BeforeEach
    void configurar() {
        cliente = WebTestClient.bindToServer().baseUrl("http://localhost:" + porta).build();
    }

    @Test
    void deveLiberarOPreflightDoClient() {
        cliente.options().uri("/api/v1/empresas")
                .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200")
                .expectHeader().value(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, metodos ->
                        org.assertj.core.api.Assertions.assertThat(metodos).contains("PATCH"));
    }

    @Test
    void deveRecusarOrigemDesconhecida() {
        cliente.options().uri("/api/v1/empresas")
                .header(HttpHeaders.ORIGIN, "http://malicioso.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                .exchange()
                .expectStatus().isForbidden();
    }
}
