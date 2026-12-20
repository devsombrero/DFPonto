package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RetornoColaboradorMapperTest {

    @Test
    void toResponseDeveCopiarTodosOsCampos() {
        Colaborador colaborador = TrabalhadorFixture.colaborador();

        RetornoColaborador retorno = RetornoColaboradorMapper.toResponse(colaborador);

        assertThat(retorno.id()).isEqualTo(TrabalhadorFixture.ID);
        assertThat(retorno.tenantId()).isEqualTo("tenant-1");
        assertThat(retorno.matricula()).isEqualTo("0001");
        assertThat(retorno.nome()).isEqualTo(TrabalhadorFixture.NOME);
        assertThat(retorno.nomeSocial()).isEqualTo("Maria");
        assertThat(retorno.cpf().getCpf()).isEqualTo(TrabalhadorFixture.CPF);
        assertThat(retorno.rg()).isSameAs(colaborador.getRg());
        assertThat(retorno.pisPasep()).isSameAs(colaborador.getPisPasep());
        assertThat(retorno.dataNascimento()).isEqualTo(colaborador.getDataNascimento());
        assertThat(retorno.sexo()).isEqualTo(colaborador.getSexo());
        assertThat(retorno.estadoCivil()).isEqualTo(colaborador.getEstadoCivil());
        assertThat(retorno.nacionalidade()).isEqualTo("Brasileira");
        assertThat(retorno.filiacao()).isSameAs(colaborador.getFiliacao());
        assertThat(retorno.contatos()).isSameAs(colaborador.getContatos());
        assertThat(retorno.endereco()).isSameAs(colaborador.getEndereco());
        assertThat(retorno.documentos()).isSameAs(colaborador.getDocumentos());
        assertThat(retorno.fotoPerfil()).isEqualTo("https://foto/maria.jpg");
        assertThat(retorno.status()).isEqualTo(Status.ATIVO);
        assertThat(retorno.createdAt()).isEqualTo(TrabalhadorFixture.DATA);
        assertThat(retorno.updatedAt()).isEqualTo(TrabalhadorFixture.DATA);
    }

    @Test
    void toResponsePaginadoDeveManterMetadados() {
        Paginado<RetornoColaborador> retorno = RetornoColaboradorMapper.toResponse(
                new Paginado<>(List.of(TrabalhadorFixture.colaborador()), 0, 1, 1, 10)
        );

        assertThat(retorno.getConteudo()).extracting(RetornoColaborador::id).containsExactly(TrabalhadorFixture.ID);
        assertThat(retorno.getPaginaAtual()).isZero();
        assertThat(retorno.getTotalPaginas()).isEqualTo(1);
        assertThat(retorno.getTotalConteudo()).isEqualTo(1);
        assertThat(retorno.getTamanhoElementos()).isEqualTo(10);
    }
}
