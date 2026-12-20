package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.entity;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "cColaborador")
public record ColaboradorEntity (

        @Id
        String id,

        @Field("cTenant")
        String tenantId,

        @Field("cMatricula")
        String matricula,

        @Field("dNome")
        String nome,

        @Field("dNomeSocial")
        String nomeSocial,

        @Field("oCpf")
        Cpf cpf,

        @Field("oRg")
        Rg rg,

        @Field("oPisPasep")
        PisPasep pisPasep,

        @Field("dtNascimento")
        LocalDate dataNascimento,

        @Field("dSexo")
        Sexo sexo,

        @Field("dEstadoCivil")
        EstadoCivil estadoCivil,

        @Field("dNacionalidade")
        String nacionalidade,

        @Field("oFiliacao")
        Filiacao filiacao,

        @Field("oContatos")
        Contatos contatos,

        @Field("oEndereco")
        Endereco endereco,

        @Field("oDocumentos")
        Documentos documentos,

        @Field("dFotoPerfil")
        String fotoPerfil,

        @Field("dStatus")
        Status status,

        @Field("dhCriacao")
        @CreatedDate
        LocalDateTime createdAt,

        @Field("dhAtualizacao")
        @LastModifiedDate
        LocalDateTime updatedAt

) {
}