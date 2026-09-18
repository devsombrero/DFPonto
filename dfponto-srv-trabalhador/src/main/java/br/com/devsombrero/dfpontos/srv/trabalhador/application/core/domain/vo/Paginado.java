package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo;

import java.io.Serializable;
import java.util.List;

public class Paginado<T> implements Serializable {

    private List<T> conteudo;
    private Integer paginaAtual;
    private Integer totalPaginas;
    private Integer totalConteudo;
    private Integer tamanhoElementos;

    public Paginado() {}

    public Paginado(
            List<T> conteudo,
            Integer paginaAtual,
            Integer totalPaginas,
            Integer totalConteudo,
            Integer tamanhoElementos
    ) {
        this.conteudo = conteudo;
        this.paginaAtual = paginaAtual;
        this.totalPaginas = totalPaginas;
        this.totalConteudo = totalConteudo;
        this.tamanhoElementos = tamanhoElementos;
    }

    public List<T> getConteudo() {
        return conteudo;
    }

    public void setConteudo(List<T> conteudo) {
        this.conteudo = conteudo;
    }

    public Integer getPaginaAtual() {
        return paginaAtual;
    }

    public void setPaginaAtual(Integer paginaAtual) {
        this.paginaAtual = paginaAtual;
    }

    public Integer getTotalPaginas() {
        return totalPaginas;
    }

    public void setTotalPaginas(Integer totalPaginas) {
        this.totalPaginas = totalPaginas;
    }

    public Integer getTotalConteudo() {
        return totalConteudo;
    }

    public void setTotalConteudo(Integer totalConteudo) {
        this.totalConteudo = totalConteudo;
    }

    public Integer getTamanhoElementos() {
        return tamanhoElementos;
    }

    public void setTamanhoElementos(Integer tamanhoElementos) {
        this.tamanhoElementos = tamanhoElementos;
    }
}
