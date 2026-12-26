package br.com.devsombrero.dfponto.srv.ferias.domain.enumerator;

public enum TipoReferencia {
    VINCULO("Vínculo não encontrado ou inativo: ");

    private final String mensagemIndisponivel;

    TipoReferencia(String mensagemIndisponivel) {
        this.mensagemIndisponivel = mensagemIndisponivel;
    }

    public String mensagemIndisponivel(String id) {
        return mensagemIndisponivel + id;
    }
}
