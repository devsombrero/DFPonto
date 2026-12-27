package api.steps;

import api.context.ContextoApi;
import api.support.Requisicoes;
import io.cucumber.java.pt.Dado;

/**
 * Pré-condições de negócio montadas pelo gateway. Cada cadastro guarda o id
 * com o nome do recurso ({{empresa}}, {{cargo}}, {{vinculo}}...). Cadastros
 * que dependem de réplicas via Kafka são repetidos até serem aceitos.
 */
public class CadastroSteps {

    private final ContextoApi ctx;

    public CadastroSteps(ContextoApi ctx) {
        this.ctx = ctx;
    }

    @Dado("que o {word} informado é {string}")
    public void informado(String nome, String valor) {
        ctx.guardar(nome, valor);
    }

    @Dado("que existe uma empresa ativa")
    public void empresa() {
        Requisicoes.cadastrar(ctx, "/api/v1/empresas", "empresa", "empresa");
    }

    @Dado("que existe um cargo ativo")
    public void cargo() {
        Requisicoes.cadastrar(ctx, "/api/v1/cargos", "cargo", "cargo");
    }

    @Dado("que existe um departamento ativo")
    public void departamento() {
        Requisicoes.cadastrar(ctx, "/api/v1/departamentos", "departamento", "departamento");
    }

    @Dado("que existe uma jornada comercial de 40 horas")
    public void jornada() {
        Requisicoes.cadastrar(ctx, "/api/v1/jornadas", "jornada", "jornada");
    }

    @Dado("que existe um colaborador ativo")
    public void colaborador() {
        String base = "/api/v1/colaboradores";
        Requisicoes.enviar(ctx, "POST", base, null).then().statusCode(201);
        ctx.guardar("cadastro", ctx.getResposta().path("cadastroId"));
        etapa(base + "/dados-pessoais", """
                {"cadastroId":"{{cadastro}}","nome":"Colaborador E2E {{aleatorio>nomeColaborador}}",
                 "cpf":{"cpf":"{{cpf>cpf}}"},"pisPasep":{"pisPasep":"{{pis>pis}}"},
                 "dataNascimento":"1990-05-10","sexo":"F","estadoCivil":"SOLTEIRO","nacionalidade":"Brasileira"}""");
        etapa(base + "/contatos", """
                {"cadastroId":"{{cadastro}}","contatos":{"celular":"11999990000","emailPessoal":"e2e@dfponto.com.br"}}""");
        etapa(base + "/enderecos", """
                {"cadastroId":"{{cadastro}}","endereco":{"cidade":"São Paulo","uf":"SP"}}""");
        etapa(base + "/documentos", """
                {"cadastroId":"{{cadastro}}","documentos":{"ctpsNumero":"{{digitos:7}}"}}""");
        etapa(base + "/finalizacao", """
                {"cadastroId":"{{cadastro}}"}""");
        ctx.guardar("colaborador", ctx.getResposta().path("cadastroId"));
    }

    @Dado("que existe um vínculo ativo")
    public void vinculo() {
        empresa();
        cargo();
        departamento();
        colaborador();
        Requisicoes.cadastrar(ctx, "/api/v1/vinculos", "vinculo", "vinculo");
    }

    @Dado("que existe um vínculo ativo seguindo a jornada comercial")
    public void vinculoComEscala() {
        vinculo();
        jornada();
        Requisicoes.cadastrar(ctx, "/api/v1/escalas", "escala", "escala");
    }

    @Dado("que o colaborador bateu o ponto em {string} às {string}")
    public void batidas(String data, String horarios) {
        for (String horario : horarios.split(",")) {
            String corpo = "{\"vinculoId\":\"{{vinculo}}\",\"dataHora\":\"" + data + "T" + horario.trim()
                    + ":00\",\"origem\":\"REP\"}";
            Requisicoes.aguardar(ctx, "POST", "/api/v1/marcacoes", corpo, r -> r.statusCode() == 201)
                    .then().statusCode(201);
            ctx.guardar("marcacao", ctx.getResposta().path("id"));
        }
    }

    private void etapa(String caminho, String corpo) {
        Requisicoes.enviar(ctx, "PATCH", caminho, corpo).then().statusCode(200);
    }
}
