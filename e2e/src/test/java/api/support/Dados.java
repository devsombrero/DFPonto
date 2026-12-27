package api.support;

import java.util.concurrent.ThreadLocalRandom;

public final class Dados {

    private static final String LETRAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private Dados() {}

    public static String digitos(int quantidade) {
        StringBuilder sb = new StringBuilder();
        sb.append(ThreadLocalRandom.current().nextInt(1, 10));
        for (int i = 1; i < quantidade; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(10));
        }
        return sb.toString();
    }

    public static String letras(int quantidade) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < quantidade; i++) {
            sb.append(LETRAS.charAt(ThreadLocalRandom.current().nextInt(LETRAS.length())));
        }
        return sb.toString();
    }

    public static String cpf() {
        String base = digitos(9);
        int d1 = digitoModulo11(base, 10);
        int d2 = digitoModulo11(base + d1, 11);
        return base + d1 + d2;
    }

    public static String pis() {
        String base = digitos(10);
        int[] pesos = {3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int dv = 11 - (soma % 11);
        return base + (dv >= 10 ? 0 : dv);
    }

    public static String cnpj() {
        String base = digitos(8) + "0001";
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int d1 = digitoCnpj(base, pesos1);
        int d2 = digitoCnpj(base + d1, pesos2);
        return base + d1 + d2;
    }

    private static int digitoModulo11(String numeros, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < numeros.length(); i++) {
            soma += (numeros.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    private static int digitoCnpj(String numeros, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < numeros.length(); i++) {
            soma += (numeros.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
