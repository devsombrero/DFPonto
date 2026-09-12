package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.StatusCadastro;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "cCadColaborador")
public record CadastroColaboradorEntity(

        @Id
        @Field("cCadColaborador")
        String id,

        @Field("cTenant")
        String tenantId,

        @Field("dEtapaAtual")
        EtapaCadastro etapaAtual,

        @Field("dStatus")
        StatusCadastro status,

        @Field("oColaborador")
        ColaboradorEntity colaborador,

        @Field("dhCriadoEm")
        LocalDateTime criadoEm,

        @Field("dhAtualizadoEm")
        LocalDateTime atualizadoEm

) {
}