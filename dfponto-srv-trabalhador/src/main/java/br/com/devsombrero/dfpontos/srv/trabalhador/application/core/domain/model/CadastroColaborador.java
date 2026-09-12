package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.StatusCadastro;

import java.time.LocalDateTime;

public class CadastroColaborador {

    private String id;

    private String tenantId;

    private EtapaCadastro etapaAtual;

    private StatusCadastro status;

    private Colaborador colaborador;

    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    public static CadastroColaborador criar() {

        CadastroColaborador cadastro =
                new CadastroColaborador();

        cadastro.setColaborador(new Colaborador());
        cadastro.status = StatusCadastro.EM_ANDAMENTO;
        cadastro.etapaAtual = EtapaCadastro.DADOS_PESSOAIS;
        cadastro.criadoEm = LocalDateTime.now();
        cadastro.atualizadoEm = LocalDateTime.now();

        return cadastro;
    }

    public static CadastroColaborador criar(
            String tenantId,
            Colaborador colaborador
    ) {
        CadastroColaborador cadastro = new CadastroColaborador();

        cadastro.tenantId = tenantId;
        cadastro.colaborador = colaborador;
        cadastro.status = StatusCadastro.EM_ANDAMENTO;
        cadastro.etapaAtual = EtapaCadastro.DADOS_PESSOAIS;
        cadastro.criadoEm = LocalDateTime.now();
        cadastro.atualizadoEm = LocalDateTime.now();

        return cadastro;
    }

    public void avancarPara(EtapaCadastro etapa) {
        this.etapaAtual = etapa;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void cancelar() {
        this.status = StatusCadastro.CANCELADO;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void finalizar() {
        this.status = StatusCadastro.CONCLUIDO;
        this.etapaAtual = EtapaCadastro.FINALIZADO;
        this.atualizadoEm = LocalDateTime.now();
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public EtapaCadastro getEtapaAtual() {
        return etapaAtual;
    }

    public void setEtapaAtual(EtapaCadastro etapaAtual) {
        this.etapaAtual = etapaAtual;
    }

    public StatusCadastro getStatus() {
        return status;
    }

    public void setStatus(StatusCadastro status) {
        this.status = status;
    }

    public Colaborador getColaborador() {
        return colaborador;
    }

    public void setColaborador(Colaborador colaborador) {
        this.colaborador = colaborador;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }
}
