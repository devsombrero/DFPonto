package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.StatusCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CadastroColaboradorTest {

    @Test
    void criarDeveIniciarEmDadosPessoais() {
        CadastroColaborador cadastro = CadastroColaborador.criar();

        assertThat(cadastro.getColaborador()).isNotNull();
        assertThat(cadastro.getStatus()).isEqualTo(StatusCadastro.EM_ANDAMENTO);
        assertThat(cadastro.getEtapaAtual()).isEqualTo(EtapaCadastro.DADOS_PESSOAIS);
        assertThat(cadastro.getCriadoEm()).isNotNull();
        assertThat(cadastro.getAtualizadoEm()).isNotNull();
    }

    @Test
    void criarComTenantDeveUsarColaboradorInformado() {
        Colaborador colaborador = TrabalhadorFixture.colaborador();

        CadastroColaborador cadastro = CadastroColaborador.criar("tenant-1", colaborador);

        assertThat(cadastro.getTenantId()).isEqualTo("tenant-1");
        assertThat(cadastro.getColaborador()).isSameAs(colaborador);
        assertThat(cadastro.getEtapaAtual()).isEqualTo(EtapaCadastro.DADOS_PESSOAIS);
    }

    @Test
    void transicoesDevemAtualizarEtapaEStatus() {
        CadastroColaborador cadastro = CadastroColaborador.criar();

        cadastro.avancarPara(EtapaCadastro.CONTATOS);
        assertThat(cadastro.getEtapaAtual()).isEqualTo(EtapaCadastro.CONTATOS);

        cadastro.cancelar();
        assertThat(cadastro.getStatus()).isEqualTo(StatusCadastro.CANCELADO);

        cadastro.finalizar();
        assertThat(cadastro.getStatus()).isEqualTo(StatusCadastro.CONCLUIDO);
        assertThat(cadastro.getEtapaAtual()).isEqualTo(EtapaCadastro.FINALIZADO);
    }

    @Test
    void settersDevemAlterarValores() {
        CadastroColaborador cadastro = new CadastroColaborador();
        cadastro.setId("1");
        cadastro.setStatus(StatusCadastro.CONCLUIDO);
        cadastro.setEtapaAtual(EtapaCadastro.FOTO);
        cadastro.setCriadoEm(TrabalhadorFixture.DATA);
        cadastro.setAtualizadoEm(TrabalhadorFixture.DATA);

        assertThat(cadastro.getId()).isEqualTo("1");
        assertThat(cadastro.getStatus()).isEqualTo(StatusCadastro.CONCLUIDO);
        assertThat(cadastro.getEtapaAtual()).isEqualTo(EtapaCadastro.FOTO);
        assertThat(cadastro.getCriadoEm()).isEqualTo(TrabalhadorFixture.DATA);
        assertThat(cadastro.getAtualizadoEm()).isEqualTo(TrabalhadorFixture.DATA);
    }
}
