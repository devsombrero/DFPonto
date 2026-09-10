package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo;

import java.io.Serializable;

public class Filiacao implements Serializable {

    private String mae;

    private String pai;

    public String getMae() {
        return mae;
    }

    public void setMae(String mae) {
        this.mae = mae;
    }

    public String getPai() {
        return pai;
    }

    public void setPai(String pai) {
        this.pai = pai;
    }
}
