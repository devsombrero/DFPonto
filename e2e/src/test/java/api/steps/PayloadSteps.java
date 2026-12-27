package api.steps;

import api.context.ContextoApi;
import api.support.Placeholders;
import api.support.Requisicoes;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.pt.Quando;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Envia um payload de src/test/resources/payloads alterando campos pontuais.
 * Na tabela, o campo aceita caminho com ponto (endereco.cep, dias.0.saida) e o valor
 * "<remover>" retira o campo do corpo.
 */
public class PayloadSteps {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final ContextoApi ctx;

    public PayloadSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Quando("eu enviar um {word} para {string} com o payload {string}")
    public void enviar(String metodo, String caminho, String payload) {
        Requisicoes.enviar(ctx, metodo, caminho, corpo(payload, List.of()));
    }

    @Quando("eu enviar um {word} para {string} com o payload {string} alterando:")
    public void enviarAlterando(String metodo, String caminho, String payload, DataTable campos) {
        Requisicoes.enviar(ctx, metodo, caminho, corpo(payload, campos.asMaps()));
    }

    @Quando("eu enviar um {word} para {string} com o payload {string} até receber o status {int}")
    public void enviarAteStatus(String metodo, String caminho, String payload, int status) {
        aguardar(metodo, caminho, corpo(payload, List.of()), r -> r.statusCode() == status);
    }

    @Quando("eu enviar um {word} para {string} com o payload {string} até receber o status {int} alterando:")
    public void enviarAteStatusAlterando(String metodo, String caminho, String payload, int status,
                                         DataTable campos) {
        aguardar(metodo, caminho, corpo(payload, campos.asMaps()), r -> r.statusCode() == status);
    }

    @Quando("eu enviar um {word} para {string} com o payload {string} até receber a mensagem {string}")
    public void enviarAteMensagem(String metodo, String caminho, String payload, String mensagem) {
        String esperada = Placeholders.resolver(mensagem, ctx);
        aguardar(metodo, caminho, corpo(payload, List.of()),
                r -> String.valueOf((Object) r.path("mensagem")).contains(esperada));
    }

    @Quando("eu enviar um {word} para {string} com o payload {string} até receber a mensagem {string} alterando:")
    public void enviarAteMensagemAlterando(String metodo, String caminho, String payload, String mensagem,
                                           DataTable campos) {
        String esperada = Placeholders.resolver(mensagem, ctx);
        aguardar(metodo, caminho, corpo(payload, campos.asMaps()),
                r -> String.valueOf((Object) r.path("mensagem")).contains(esperada));
    }

    private void aguardar(String metodo, String caminho, String corpo, Predicate<Response> condicao) {
        Requisicoes.aguardar(ctx, metodo, caminho, corpo, condicao);
    }

    private String corpo(String payload, List<Map<String, String>> campos) {
        try {
            ObjectNode raiz = (ObjectNode) JSON.readTree(
                    Placeholders.resolver(Requisicoes.payload(payload), ctx));
            for (Map<String, String> linha : campos) {
                alterar(raiz, linha.get("campo"), Placeholders.resolver(linha.get("valor"), ctx));
            }
            return JSON.writeValueAsString(raiz);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao montar o payload " + payload, e);
        }
    }

    private static void alterar(ObjectNode raiz, String caminho, String valor) {
        String[] partes = caminho.split("[.]");
        JsonNode atual = raiz;
        for (int i = 0; i < partes.length - 1; i++) {
            JsonNode filho = atual.isArray() ? atual.get(Integer.parseInt(partes[i])) : atual.get(partes[i]);
            if (filho == null || !filho.isContainerNode()) {
                filho = ((ObjectNode) atual).putObject(partes[i]);
            }
            atual = filho;
        }
        String campo = partes[partes.length - 1];
        boolean remover = "<remover>".equals(valor);
        if (atual instanceof ArrayNode lista) {
            int indice = Integer.parseInt(campo);
            if (remover) lista.remove(indice); else lista.set(indice, literal(valor));
        } else if (remover) {
            ((ObjectNode) atual).remove(campo);
        } else {
            ((ObjectNode) atual).set(campo, literal(valor));
        }
    }

    private static JsonNode literal(String valor) {
        if (valor == null || valor.isEmpty()) return JSON.getNodeFactory().textNode("");
        if (valor.equals("null") || valor.equals("true") || valor.equals("false")
                || valor.startsWith("[") || valor.startsWith("{") || valor.matches("-?[0-9]+([.][0-9]+)?")) {
            try {
                return JSON.readTree(valor);
            } catch (Exception ignorado) {
                return JSON.getNodeFactory().textNode(valor);
            }
        }
        return JSON.getNodeFactory().textNode(valor);
    }
}
