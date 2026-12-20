package br.com.devsombrero.dfponto.srv.departamento.support;

import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;

import java.time.LocalDateTime;

public final class DepartamentoFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a7";
    public static final String NOME = "Tecnologia da Informação";
    public static final String CODIGO = "TI01";
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private DepartamentoFixture() {
    }

    public static Departamento departamentoNovo() {
        return new Departamento(NOME, CODIGO, "Sistemas e infraestrutura", "CC-100", null);
    }

    public static Departamento departamentoSalvo() {
        return new Departamento(ID, NOME, CODIGO, "Sistemas e infraestrutura", "CC-100",
                StatusDepartamento.ATIVO, DATA, DATA);
    }

    public static RetornoDepartamento retornoDepartamento() {
        return new RetornoDepartamento(ID, NOME, CODIGO, "Sistemas e infraestrutura", "CC-100",
                StatusDepartamento.ATIVO, DATA, DATA);
    }

    public static String jsonValido() {
        return jsonComCodigo(CODIGO);
    }

    public static String jsonComCodigo(String codigo) {
        return """
                {
                  "nome": "Tecnologia da Informação",
                  "codigo": "%s",
                  "descricao": "Sistemas e infraestrutura",
                  "centroCusto": "CC-100"
                }
                """.formatted(codigo);
    }
}
