package br.com.devsombrero.dfponto.srv.empresa.domain.model;

import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmpresaTest {

    @Test
    void construtorDeCadastroDeveDeixarIdEDatasNulos() {
        Empresa empresa = EmpresaFixture.empresaNova();

        assertThat(empresa.id()).isNull();
        assertThat(empresa.dataCriacao()).isNull();
        assertThat(empresa.dataAtualizacao()).isNull();
        assertThat(empresa.cnpj()).isEqualTo(EmpresaFixture.CNPJ);
    }

    @Test
    void comStatusDeveAlterarSomenteOStatus() {
        Empresa salva = EmpresaFixture.empresaSalva();

        Empresa inativa = salva.comStatus(StatusEmpresa.INATIVA);

        assertThat(inativa.status()).isEqualTo(StatusEmpresa.INATIVA);
        assertThat(inativa.comStatus(StatusEmpresa.ATIVA)).isEqualTo(salva);
    }
}
