package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Contatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Documentos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Endereco;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Rg;

import java.time.LocalDate;

public record RequisicaoAtualizacaoColaborador(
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
        Status status
) {
}
