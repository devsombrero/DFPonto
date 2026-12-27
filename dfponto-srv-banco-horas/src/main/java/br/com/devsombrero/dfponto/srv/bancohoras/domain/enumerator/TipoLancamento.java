package br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator;

public enum TipoLancamento {
    CREDITO,
    DEBITO,
    AJUSTE,
    COMPENSACAO,
    PAGAMENTO;

    public boolean manual() {
        return this == AJUSTE || this == COMPENSACAO || this == PAGAMENTO;
    }

    public boolean consomeSaldo() {
        return this == COMPENSACAO || this == PAGAMENTO;
    }
}
