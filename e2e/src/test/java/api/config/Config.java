package api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            PROPS.load(in);
        } catch (IOException | NullPointerException e) {
            throw new IllegalStateException("config.properties não encontrado", e);
        }
    }

    private Config() {}

    public static String get(String chave) {
        // 1º: -Dapi.url=... na linha de comando
        // 2º: variável de ambiente API_URL
        // 3º: config.properties
        String doSistema = System.getProperty(chave);
        if (doSistema != null) return doSistema;

        String variavel = chave.toUpperCase().replace('.', '_');
        String doAmbiente = System.getenv(variavel);
        if (doAmbiente != null) return doAmbiente;

        return PROPS.getProperty(chave);
    }

    public static String apiUrl() {
        return get("api.url");
    }
}
