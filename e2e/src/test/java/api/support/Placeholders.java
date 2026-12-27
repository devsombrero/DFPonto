package api.support;

import api.context.ContextoApi;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolve marcadores {{...}} em caminhos, corpos e valores esperados.
 * {{nome}} lê um valor guardado; {{gerador>nome}} gera e guarda.
 * Geradores: cpf, pis, cnpj, aleatorio, digitos:N, texto:N, data:BASE[+-N].
 * BASE de data: hoje ou semana-N (segunda-feira de N semanas atrás).
 */
public final class Placeholders {

    private static final Pattern MARCADOR = Pattern.compile("[{][{]([^}]+)[}][}]");
    private static final Pattern DATA = Pattern.compile("(hoje|semana-([0-9]+))([+-][0-9]+)?");

    private Placeholders() {}

    public static String resolver(String texto, ContextoApi ctx) {
        if (texto == null) return null;
        Matcher m = MARCADOR.matcher(texto);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(valor(m.group(1).trim(), ctx)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String valor(String expressao, ContextoApi ctx) {
        String destino = null;
        int seta = expressao.indexOf('>');
        if (seta >= 0) {
            destino = expressao.substring(seta + 1).trim();
            expressao = expressao.substring(0, seta).trim();
        }
        if (destino == null && ctx.possui(expressao)) return ctx.valor(expressao);
        String valor = gerar(expressao, ctx);
        if (destino != null) ctx.guardar(destino, valor);
        return valor;
    }

    private static String gerar(String expressao, ContextoApi ctx) {
        String[] partes = expressao.split(":", 2);
        return switch (partes[0]) {
            case "cpf" -> Dados.cpf();
            case "pis" -> Dados.pis();
            case "cnpj" -> Dados.cnpj();
            case "aleatorio" -> Dados.letras(8);
            case "digitos" -> Dados.digitos(Integer.parseInt(partes[1]));
            case "texto" -> "a".repeat(Integer.parseInt(partes[1]));
            case "data" -> data(partes[1]).toString();
            default -> ctx.valor(expressao);
        };
    }

    public static LocalDate data(String expressao) {
        Matcher m = DATA.matcher(expressao.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Data inválida no marcador: " + expressao);
        }
        LocalDate hoje = LocalDate.now();
        LocalDate base = m.group(2) == null
                ? hoje
                : hoje.with(DayOfWeek.MONDAY).minusWeeks(Long.parseLong(m.group(2)));
        return m.group(3) == null ? base : base.plusDays(Long.parseLong(m.group(3)));
    }
}
