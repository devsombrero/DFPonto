package api.hooks;

import api.context.ContextoApi;
import io.cucumber.java.After;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;

public class Hooks {

    private final ContextoApi ctx;

    public Hooks(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @BeforeAll
    public static void configurarRestAssured() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @After
    public void anexarResposta(Scenario cenario) {
        if (cenario.isFailed() && ctx.getResposta() != null) {
            cenario.attach(
                    ctx.getResposta().asPrettyString(),
                    "application/json",
                    "Resposta da API");
        }
    }
}
