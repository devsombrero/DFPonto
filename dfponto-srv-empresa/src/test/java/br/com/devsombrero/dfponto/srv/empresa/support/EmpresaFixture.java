package br.com.devsombrero.dfponto.srv.empresa.support;

import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Endereco;

import java.time.LocalDateTime;

public final class EmpresaFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a7";
    public static final String CNPJ = "12345678000199";
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private EmpresaFixture() {
    }

    public static Endereco endereco() {
        return new Endereco("Rua das Flores", "100", "Sala 2", "Centro", "São Paulo", "SP", "01001000");
    }

    public static Empresa empresaNova() {
        return new Empresa("DF Ponto Ltda", "DF Ponto", CNPJ, "123456789",
                "contato@dfponto.com", "11999990000", endereco(), null);
    }

    public static Empresa empresaSalva() {
        return new Empresa(ID, "DF Ponto Ltda", "DF Ponto", CNPJ, "123456789",
                "contato@dfponto.com", "11999990000", endereco(), StatusEmpresa.ATIVA, DATA, DATA);
    }

    public static RetornoEmpresa retornoEmpresa() {
        return new RetornoEmpresa(ID, "DF Ponto Ltda", "DF Ponto", CNPJ, "123456789",
                "contato@dfponto.com", "11999990000", endereco(), StatusEmpresa.ATIVA, DATA, DATA);
    }

    public static String jsonValido() {
        return jsonComCnpj(CNPJ);
    }

    public static String jsonComCnpj(String cnpj) {
        return """
                {
                  "razaoSocial": "DF Ponto Ltda",
                  "nomeFantasia": "DF Ponto",
                  "cnpj": "%s",
                  "inscricaoEstadual": "123456789",
                  "email": "contato@dfponto.com",
                  "telefone": "11999990000",
                  "endereco": {
                    "logradouro": "Rua das Flores",
                    "numero": "100",
                    "complemento": "Sala 2",
                    "bairro": "Centro",
                    "cidade": "São Paulo",
                    "uf": "SP",
                    "cep": "01001000"
                  }
                }
                """.formatted(cnpj);
    }
}
