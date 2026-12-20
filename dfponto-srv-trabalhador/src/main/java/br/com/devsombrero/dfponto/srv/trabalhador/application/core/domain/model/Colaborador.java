    package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model;

    import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EstadoCivil;
    import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Sexo;
    import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
    import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.*;

    import java.io.Serializable;
    import java.time.LocalDate;
    import java.time.LocalDateTime;

    public class Colaborador implements Serializable {

        private String id;

        private String tenantId;

        private String matricula;

        private String nome;

        private String nomeSocial;

        private Cpf cpf;

        private Rg rg;

        private PisPasep pisPasep;

        private LocalDate dataNascimento;

        private Sexo sexo;

        private EstadoCivil estadoCivil;

        private String nacionalidade;

        private Filiacao filiacao;

        private Contatos contatos;

        private Endereco endereco;

        private Documentos documentos;

        private String fotoPerfil;
        private Status status;

        private LocalDateTime createdAt;

        private LocalDateTime updatedAt;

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

        public String getMatricula() {
            return matricula;
        }

        public void setMatricula(String matricula) {
            this.matricula = matricula;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getNomeSocial() {
            return nomeSocial;
        }

        public void setNomeSocial(String nomeSocial) {
            this.nomeSocial = nomeSocial;
        }

        public Cpf getCpf() {
            return cpf;
        }

        public void setCpf(Cpf cpf) {
            this.cpf = cpf;
        }

        public Rg getRg() {
            return rg;
        }

        public void setRg(Rg rg) {
            this.rg = rg;
        }

        public PisPasep getPisPasep() {
            return pisPasep;
        }

        public void setPisPasep(PisPasep pisPasep) {
            this.pisPasep = pisPasep;
        }

        public LocalDate getDataNascimento() {
            return dataNascimento;
        }

        public void setDataNascimento(LocalDate dataNascimento) {
            this.dataNascimento = dataNascimento;
        }

        public Sexo getSexo() {
            return sexo;
        }

        public void setSexo(Sexo sexo) {
            this.sexo = sexo;
        }

        public EstadoCivil getEstadoCivil() {
            return estadoCivil;
        }

        public void setEstadoCivil(EstadoCivil estadoCivil) {
            this.estadoCivil = estadoCivil;
        }

        public String getNacionalidade() {
            return nacionalidade;
        }

        public void setNacionalidade(String nacionalidade) {
            this.nacionalidade = nacionalidade;
        }

        public Filiacao getFiliacao() {
            return filiacao;
        }

        public void setFiliacao(Filiacao filiacao) {
            this.filiacao = filiacao;
        }

        public Contatos getContatos() {
            return contatos;
        }

        public void setContatos(Contatos contatos) {
            this.contatos = contatos;
        }

        public Endereco getEndereco() {
            return endereco;
        }

        public void setEndereco(Endereco endereco) {
            this.endereco = endereco;
        }

        public Documentos getDocumentos() {
            return documentos;
        }

        public void setDocumentos(Documentos documentos) {
            this.documentos = documentos;
        }

        public String getFotoPerfil() {
            return fotoPerfil;
        }

        public void setFotoPerfil(String fotoPerfil) {
            this.fotoPerfil = fotoPerfil;
        }

        public Status getStatus() {
            return status;
        }

        public void setStatus(Status status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }

        public void preencherDadosPessoais(
                String nome,
                String nomeSocial,
                Cpf cpf,
                Rg rg,
                PisPasep pisPasep,
                LocalDate dataNascimento,
                Sexo sexo,
                EstadoCivil estadoCivil,
                String nacionalidade,
                Filiacao filiacao
        ) {
            this.nome = nome;
            this.nomeSocial = nomeSocial;
            this.cpf = cpf;
            this.rg = rg;
            this.pisPasep = pisPasep;
            this.dataNascimento = dataNascimento;
            this.sexo = sexo;
            this.estadoCivil = estadoCivil;
            this.nacionalidade = nacionalidade;
            this.filiacao = filiacao;
        }
    }
