package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;

import java.io.Serializable;

public class PisPasep implements Serializable {

    private static final int[] PESOS = {3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private String pisPasep;

    public PisPasep() {}

    public PisPasep(String pisPasep) {
        this.pisPasep = pisPasep;
    }

    public String getPisPasep() {
        return pisPasep;
    }

    public void setPisPasep(String pisPasep) {
        this.pisPasep = pisPasep;
    }

    public static boolean valido(String valor) {
        String digitos = Cpf.normalizar(valor);
        if (digitos == null || digitos.length() != PESOS.length + 1 || digitos.chars().distinct().count() == 1) {
            return false;
        }
        int soma = 0;
        for (int i = 0; i < PESOS.length; i++) {
            soma += (digitos.charAt(i) - '0') * PESOS[i];
        }
        int resto = soma % 11;
        int digito = resto < 2 ? 0 : 11 - resto;
        return digito == digitos.charAt(PESOS.length) - '0';
    }

    public PisPasep validado() {
        if (!valido(pisPasep)) {
            throw new RequisicaoInvalidaException("PIS/PASEP inválido: " + pisPasep);
        }
        return new PisPasep(Cpf.normalizar(pisPasep));
    }

    public boolean informado() {
        return pisPasep != null && !pisPasep.isBlank();
    }
}
