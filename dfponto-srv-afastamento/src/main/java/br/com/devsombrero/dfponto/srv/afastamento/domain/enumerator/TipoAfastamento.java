package br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator;

public enum TipoAfastamento {
    ATESTADO_MEDICO(15, true),
    AUXILIO_DOENCA(null, false),
    ACIDENTE_TRABALHO(null, false),
    LICENCA_MATERNIDADE(120, true),
    LICENCA_PATERNIDADE(5, true),
    LICENCA_CASAMENTO(3, true),
    LICENCA_NOJO(2, true),
    DOACAO_SANGUE(1, true),
    SERVICO_MILITAR(null, false),
    OUTROS(null, true);

    private final Integer diasMaximos;
    private final boolean exigeDataFim;

    TipoAfastamento(Integer diasMaximos, boolean exigeDataFim) {
        this.diasMaximos = diasMaximos;
        this.exigeDataFim = exigeDataFim;
    }

    public Integer diasMaximos() {
        return diasMaximos;
    }

    public boolean exigeDataFim() {
        return exigeDataFim;
    }
}
