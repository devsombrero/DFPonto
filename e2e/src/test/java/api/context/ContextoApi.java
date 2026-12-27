package api.context;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ContextoApi {

    private Response resposta;
    private final Map<String, String> variaveis = new HashMap<>();
    private final Map<String, String> cabecalhos = new LinkedHashMap<>();

    public Response getResposta() { return resposta; }
    public void setResposta(Response r) { this.resposta = r; }

    public void guardar(String nome, String valor) { variaveis.put(nome, valor); }

    public String valor(String nome) {
        String valor = variaveis.get(nome);
        if (valor == null) {
            throw new IllegalStateException("Nenhum valor guardado como '" + nome + "' neste cenário");
        }
        return valor;
    }

    public boolean possui(String nome) { return variaveis.containsKey(nome); }

    public void cabecalho(String nome, String valor) { cabecalhos.put(nome, valor); }
    public Map<String, String> cabecalhos() { return cabecalhos; }
}
