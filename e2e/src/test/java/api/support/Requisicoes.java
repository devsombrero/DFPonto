package api.support;

import api.config.Config;
import api.context.ContextoApi;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Predicate;

public final class Requisicoes {

    private Requisicoes() {}

    public static Response enviar(ContextoApi ctx, String metodo, String caminho, String corpo) {
        RequestSpecification req = Specs.requisicao().headers(ctx.cabecalhos());
        if (corpo != null) {
            req.body(Placeholders.resolver(corpo, ctx));
        }
        Response resposta = req.when().request(Method.valueOf(metodo), Placeholders.resolver(caminho, ctx));
        ctx.setResposta(resposta);
        return resposta;
    }

    public static Response aguardar(ContextoApi ctx, String metodo, String caminho, String corpo,
                                    Predicate<Response> condicao) {
        long limite = System.currentTimeMillis() + Long.parseLong(Config.get("espera.segundos")) * 1000;
        String corpoResolvido = corpo == null ? null : Placeholders.resolver(corpo, ctx);
        Response resposta = enviar(ctx, metodo, caminho, corpoResolvido);
        while (!condicao.test(resposta) && System.currentTimeMillis() < limite) {
            pausar();
            resposta = enviar(ctx, metodo, caminho, corpoResolvido);
        }
        return resposta;
    }

    public static Response cadastrar(ContextoApi ctx, String caminho, String payload, String guardarComo) {
        Response resposta = aguardar(ctx, "POST", caminho, payload(payload), r -> r.statusCode() == 201);
        resposta.then().statusCode(201);
        ctx.guardar(guardarComo, resposta.path("id"));
        return resposta;
    }

    public static String payload(String nome) {
        try (InputStream in = Requisicoes.class.getClassLoader()
                .getResourceAsStream("payloads/" + nome + ".json")) {
            if (in == null) throw new IllegalStateException("Payload não encontrado: " + nome);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void pausar() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
