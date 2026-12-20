package br.com.devsombrero.dfponto.srv.cargo.support;

import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;

import java.time.LocalDateTime;

public final class CargoFixture {

    public static final String ID = "6650f1c2e9b1e8a3d4c5b6a7";
    public static final String NOME = "Analista de Sistemas";
    public static final String CBO = "212405";
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 30);

    private CargoFixture() {
    }

    public static Cargo cargoNovo() {
        return new Cargo(NOME, CBO, "Desenvolve e mantém sistemas", "Pleno", null);
    }

    public static Cargo cargoSalvo() {
        return new Cargo(ID, NOME, CBO, "Desenvolve e mantém sistemas", "Pleno",
                StatusCargo.ATIVO, DATA, DATA);
    }

    public static RetornoCargo retornoCargo() {
        return new RetornoCargo(ID, NOME, CBO, "Desenvolve e mantém sistemas", "Pleno",
                StatusCargo.ATIVO, DATA, DATA);
    }

    public static String jsonValido() {
        return jsonComNome(NOME);
    }

    public static String jsonComNome(String nome) {
        return """
                {
                  "nome": "%s",
                  "cbo": "212405",
                  "descricao": "Desenvolve e mantém sistemas",
                  "nivel": "Pleno"
                }
                """.formatted(nome);
    }
}
