package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo;

import java.io.Serializable;

public class Cpf implements Serializable {

    private String cpf;

    public Cpf() {}

    public Cpf(String cpf) {
        this.cpf = cpf;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
