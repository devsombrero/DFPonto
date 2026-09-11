package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo;

import java.io.Serializable;

public class Contatos implements Serializable {

    private String emailCorporativo;

    private String emailPessoal;

    private String celular;

    private String telefone;

    public Contatos() {}

    public Contatos(
            String emailCorporativo,
            String emailPessoal,
            String celular,
            String telefone
    ) {
        this.emailCorporativo = emailCorporativo;
        this.emailPessoal = emailPessoal;
        this.celular = celular;
        this.telefone = telefone;
    }

    public String getEmailCorporativo() {
        return emailCorporativo;
    }

    public void setEmailCorporativo(String emailCorporativo) {
        this.emailCorporativo = emailCorporativo;
    }

    public String getEmailPessoal() {
        return emailPessoal;
    }

    public void setEmailPessoal(String emailPessoal) {
        this.emailPessoal = emailPessoal;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}
