package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Contatos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Documentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Endereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Rg;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RetornoColaborador(

        String id,
        String tenantId,
        String matricula,

        String nome,
        String nomeSocial,

        Cpf cpf,
        Rg rg,
        PisPasep pisPasep,

        LocalDate dataNascimento,
        Sexo sexo,
        EstadoCivil estadoCivil,
        String nacionalidade,

        Filiacao filiacao,
        Contatos contatos,
        Endereco endereco,
        Documentos documentos,

        String fotoPerfil,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}