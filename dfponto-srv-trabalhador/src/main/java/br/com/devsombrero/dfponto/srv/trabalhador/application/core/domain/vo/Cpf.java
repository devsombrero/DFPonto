package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;

import java.io.Serializable;

public class Cpf implements Serializable {

    private static final int TAMANHO = 11;

    private String cpf;

    public Cpf() {}

    public Cpf(String cpf) {
        this.cpf = cpf;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public static String normalizar(String valor) {
        return valor == null ? null : valor.replaceAll("\\D", "");
    }

    public static boolean valido(String valor) {
        String digitos = normalizar(valor);
        if (digitos == null || digitos.length() != TAMANHO || digitos.chars().distinct().count() == 1) {
            return false;
        }
        return digitoVerificador(digitos, 9) == digitos.charAt(9) - '0'
                && digitoVerificador(digitos, 10) == digitos.charAt(10) - '0';
    }

    public Cpf validado() {
        if (!valido(cpf)) {
            throw new RequisicaoInvalidaException("CPF inválido: " + cpf);
        }
        return new Cpf(normalizar(cpf));
    }

    private static int digitoVerificador(String digitos, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (digitos.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
