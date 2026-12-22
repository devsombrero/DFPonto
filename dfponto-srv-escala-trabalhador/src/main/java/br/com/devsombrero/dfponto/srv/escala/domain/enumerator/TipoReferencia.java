package br.com.devsombrero.dfponto.srv.escala.domain.enumerator;

public enum TipoReferencia {
    VINCULO("Vínculo não encontrado ou inativo: "),
    JORNADA("Jornada não encontrada: ");

    private final String mensagemIndisponivel;

    TipoReferencia(String mensagemIndisponivel) {
        this.mensagemIndisponivel = mensagemIndisponivel;
    }

    public String mensagemIndisponivel(String id) {
        return mensagemIndisponivel + id;
    }
}
