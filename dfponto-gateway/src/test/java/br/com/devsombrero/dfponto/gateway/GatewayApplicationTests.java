package br.com.devsombrero.dfponto.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class GatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void deveRegistrarUmaRotaPorServico() {
        List<String> ids = routeLocator.getRoutes()
                .map(Route::getId)
                .collectList()
                .block();

        assertThat(ids).containsExactlyInAnyOrder(
                "trabalhador", "vinculo-trabalhador", "cargo", "departamento",
                "jornada", "escala-trabalhador", "marcacao-ponto", "apuracao-diaria",
                "banco-horas", "afastamento", "ferias", "empresa"
        );
    }
}
