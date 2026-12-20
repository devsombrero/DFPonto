package br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator;

public enum TipoReferencia {
    EMPRESA("Empresa não encontrada ou inativa: "),
    TRABALHADOR("Trabalhador não encontrado ou inativo: "),
    CARGO("Cargo não encontrado ou inativo: "),
    DEPARTAMENTO("Departamento não encontrado ou inativo: ");

    private final String mensagemIndisponivel;

    TipoReferencia(String mensagemIndisponivel) {
        this.mensagemIndisponivel = mensagemIndisponivel;
    }

    public String mensagemIndisponivel(String id) {
        return mensagemIndisponivel + id;
    }
}
