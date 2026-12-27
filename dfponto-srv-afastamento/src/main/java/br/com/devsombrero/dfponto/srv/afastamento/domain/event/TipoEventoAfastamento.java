package br.com.devsombrero.dfponto.srv.afastamento.domain.event;

public final class TipoEventoAfastamento {

    public static final String AFASTAMENTO_REGISTRADO = "AFASTAMENTO_REGISTRADO";
    public static final String AFASTAMENTO_ATUALIZADO = "AFASTAMENTO_ATUALIZADO";
    public static final String AFASTAMENTO_CANCELADO = "AFASTAMENTO_CANCELADO";

    private TipoEventoAfastamento() {
    }
}
