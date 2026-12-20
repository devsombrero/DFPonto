package br.com.devsombrero.dfponto.srv.departamento.domain.model;

import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DepartamentoTest {

    @Test
    void construtorDeCadastroDeveDeixarIdEDatasNulos() {
        Departamento departamento = DepartamentoFixture.departamentoNovo();

        assertThat(departamento.id()).isNull();
        assertThat(departamento.dataCriacao()).isNull();
        assertThat(departamento.dataAtualizacao()).isNull();
        assertThat(departamento.codigo()).isEqualTo(DepartamentoFixture.CODIGO);
    }

    @Test
    void comStatusDeveAlterarSomenteOStatus() {
        Departamento salvo = DepartamentoFixture.departamentoSalvo();

        Departamento inativo = salvo.comStatus(StatusDepartamento.INATIVO);

        assertThat(inativo.status()).isEqualTo(StatusDepartamento.INATIVO);
        assertThat(inativo.comStatus(StatusDepartamento.ATIVO)).isEqualTo(salvo);
    }
}
