package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Rg;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DadosPessoaisRequest(

        @NotBlank(message = "Cadastro é obrigatório")
        String cadastroId,

        String tenantId,

        @NotBlank(message = "Nome é obrigatório")
        String nome,

        String nomeSocial,

        @NotNull(message = "CPF é obrigatório")
        Cpf cpf,

        Rg rg,

        PisPasep pisPasep,

        LocalDate dataNascimento,

        Sexo sexo,

        EstadoCivil estadoCivil,

        String nacionalidade,

        Filiacao filiacao

) {
}