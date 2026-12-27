package api.steps;

import api.context.ContextoApi;
import api.support.Placeholders;
import api.support.Requisicoes;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import io.restassured.response.Response;

import java.util.List;
import java.util.Objects;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ComumSteps {

    private final ContextoApi ctx;

    public ComumSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que eu envio o cabeçalho {string} com o valor {string}")
    public void cabecalho(String nome, String valor) {
        ctx.cabecalho(nome, Placeholders.resolver(valor, ctx));
    }

    @Quando("eu enviar um {word} para {string}")
    public void enviar(String metodo, String caminho) {
        Requisicoes.enviar(ctx, metodo, caminho, null);
    }

    @Quando("eu enviar um {word} para {string} com o corpo:")
    public void enviarComCorpo(String metodo, String caminho, String corpo) {
        Requisicoes.enviar(ctx, metodo, caminho, corpo);
    }

    @Quando("eu enviar um {word} para {string} até receber o status {int}")
    public void enviarAteStatus(String metodo, String caminho, int status) {
        Requisicoes.aguardar(ctx, metodo, caminho, null, r -> r.statusCode() == status);
    }

    @Quando("eu enviar um {word} para {string} até receber o status {int} com o corpo:")
    public void enviarComCorpoAteStatus(String metodo, String caminho, int status, String corpo) {
        Requisicoes.aguardar(ctx, metodo, caminho, corpo, r -> r.statusCode() == status);
    }

    @Quando("eu consultar {string} até o campo {string} ser {string}")
    public void consultarAteCampo(String caminho, String campo, String valor) {
        String esperado = Placeholders.resolver(valor, ctx);
        Requisicoes.aguardar(ctx, "GET", caminho, null,
                r -> r.statusCode() == 200 && esperado.equals(texto(r, campo)));
        validarCampo(campo, valor);
    }

    @Quando("eu enviar um {word} para {string} até o campo {string} ser {string} com o corpo:")
    public void enviarAteCampo(String metodo, String caminho, String campo, String valor, String corpo) {
        String esperado = Placeholders.resolver(valor, ctx);
        Requisicoes.aguardar(ctx, metodo, caminho, corpo,
                r -> r.statusCode() < 300 && esperado.equals(texto(r, campo)));
        validarCampo(campo, valor);
    }

    @E("eu guardo o campo {string} como {string}")
    public void guardarCampo(String campo, String nome) {
        String valor = texto(ctx.getResposta(), campo);
        assertTrue(valor != null, "Campo '" + campo + "' ausente na resposta");
        ctx.guardar(nome, valor);
    }

    @Entao("o status da resposta deve ser {int}")
    public void validarStatus(int status) {
        ctx.getResposta().then().statusCode(status);
    }

    @Entao("a resposta deve seguir o contrato {string}")
    public void validarContrato(String nome) {
        ctx.getResposta().then().body(matchesJsonSchemaInClasspath("schemas/" + nome + ".json"));
    }

    @Entao("a resposta deve conter um id")
    public void validarId() {
        ctx.getResposta().then().body("id", notNullValue());
    }

    @Entao("o campo {string} deve ser {string}")
    public void validarCampo(String campo, String valor) {
        assertEquals(Placeholders.resolver(valor, ctx), texto(ctx.getResposta(), campo),
                "Valor do campo '" + campo + "'");
    }

    @Entao("o campo {string} deve ser nulo")
    public void validarNulo(String campo) {
        ctx.getResposta().then().body(campo, nullValue());
    }

    @Entao("o campo {string} deve ter {int} itens")
    public void validarTamanho(String campo, int quantidade) {
        ctx.getResposta().then().body(campo, hasSize(quantidade));
    }

    @Entao("a lista {string} deve conter {string}")
    public void validarListaContem(String campo, String valor) {
        List<Object> itens = ctx.getResposta().path(campo);
        String esperado = Placeholders.resolver(valor, ctx);
        assertTrue(itens != null && itens.stream().map(String::valueOf).anyMatch(esperado::equals),
                "A lista '" + campo + "' não contém " + esperado + ": " + itens);
    }

    @Entao("a lista {string} não deve conter {string}")
    public void validarListaNaoContem(String campo, String valor) {
        List<Object> itens = ctx.getResposta().path(campo);
        String esperado = Placeholders.resolver(valor, ctx);
        assertTrue(itens == null || itens.stream().map(String::valueOf).noneMatch(esperado::equals),
                "A lista '" + campo + "' contém " + esperado);
    }

    @Entao("o cabeçalho {string} da resposta deve ser {string}")
    public void validarCabecalho(String nome, String valor) {
        ctx.getResposta().then().header(nome, equalTo(Placeholders.resolver(valor, ctx)));
    }

    @Entao("a mensagem de erro deve ser {string}")
    public void validarMensagem(String mensagem) {
        ctx.getResposta().then()
                .body(matchesJsonSchemaInClasspath("schemas/erro.json"))
                .body("mensagem", equalTo(Placeholders.resolver(mensagem, ctx)));
    }

    @Entao("a mensagem de erro deve conter {string}")
    public void validarMensagemContem(String trecho) {
        ctx.getResposta().then()
                .body(matchesJsonSchemaInClasspath("schemas/erro.json"))
                .body("mensagem", containsString(Placeholders.resolver(trecho, ctx)));
    }

    @Entao("os detalhes do erro devem conter {string}")
    public void validarDetalhe(String detalhe) {
        ctx.getResposta().then().body("detalhes", hasItem(Placeholders.resolver(detalhe, ctx)));
    }

    static String texto(Response resposta, String campo) {
        Object valor = resposta.path(campo);
        return valor == null ? null : Objects.toString(valor);
    }
}
