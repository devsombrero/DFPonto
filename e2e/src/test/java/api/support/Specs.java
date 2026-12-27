package api.support;

import api.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

public final class Specs {

    private Specs() {}

    public static RequestSpecification requisicaoBase() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.apiUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.URI)
                .build();
    }

    public static RequestSpecification requisicao() {
        return given().spec(requisicaoBase());
    }

    public static ResponseSpecification respostaRapida() {
        long limite = Long.parseLong(Config.get("api.timeout.ms"));
        return new ResponseSpecBuilder()
                .expectResponseTime(lessThan(limite))
                .build();
    }
}
