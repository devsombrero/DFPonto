package br.com.devsombrero.dfponto.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void deveGerarCorrelationIdQuandoAusente() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/empresas"));
        AtomicReference<ServerWebExchange> repassado = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            repassado.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        String gerado = repassado.get().getRequest().getHeaders()
                .getFirst(CorrelationIdFilter.HEADER_NAME);
        assertThat(gerado).isNotBlank();
        assertThat(exchange.getResponse().getHeaders()
                .getFirst(CorrelationIdFilter.HEADER_NAME)).isEqualTo(gerado);
    }

    @Test
    void deveManterCorrelationIdRecebido() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/empresas")
                        .header(CorrelationIdFilter.HEADER_NAME, "abc-123"));
        AtomicReference<ServerWebExchange> repassado = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            repassado.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertThat(repassado.get().getRequest().getHeaders()
                .getFirst(CorrelationIdFilter.HEADER_NAME)).isEqualTo("abc-123");
        assertThat(exchange.getResponse().getHeaders()
                .getFirst(CorrelationIdFilter.HEADER_NAME)).isEqualTo("abc-123");
    }
}
