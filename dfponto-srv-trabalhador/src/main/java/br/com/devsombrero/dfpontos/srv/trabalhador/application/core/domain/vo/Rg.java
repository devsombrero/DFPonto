package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo;

import java.io.Serializable;

public class Rg implements Serializable {

    private String numero;

    private String orgaoEmissor;

    private String uf;

    public Rg() {}

    public Rg(String numero) {
        this.numero = numero;
    }

    public Rg(String numero, String orgaoEmissor, String uf) {
        this.numero = numero;
        this.orgaoEmissor = orgaoEmissor;
        this.uf = uf;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getOrgaoEmissor() {
        return orgaoEmissor;
    }

    public void setOrgaoEmissor(String orgaoEmissor) {
        this.orgaoEmissor = orgaoEmissor;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }
}
