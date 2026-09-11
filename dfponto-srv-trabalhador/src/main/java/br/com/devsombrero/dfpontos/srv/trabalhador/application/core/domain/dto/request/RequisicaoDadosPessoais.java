package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Rg;

import java.time.LocalDate;

public record RequisicaoDadosPessoais(
        String cadastroId,
        String tenantId,
        String nome,
        Cpf cpf,
        Rg rg,
        LocalDate dataNascimento,
        String nomeSocial,
        PisPasep pisPasep,
        Sexo sexo,
        EstadoCivil estadoCivil,
        String nacionalidade,
        Filiacao filiacao
) {
}
