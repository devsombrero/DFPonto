package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Rg;

import java.time.LocalDate;

public record DadosPessoaisRequest(

        String cadastroId,

        String tenantId,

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
}