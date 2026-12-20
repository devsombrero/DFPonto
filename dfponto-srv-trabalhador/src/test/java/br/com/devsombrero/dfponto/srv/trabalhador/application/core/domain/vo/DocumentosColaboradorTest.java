package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentosColaboradorTest {

    @Test
    void cpfComMascaraValidoDeveSerNormalizado() {
        assertThat(Cpf.valido("529.982.247-25")).isTrue();
        assertThat(new Cpf("529.982.247-25").validado().getCpf()).isEqualTo("52998224725");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"5299822472", "11111111111", "52998224735", "52998224724"})
    void cpfInvalidoDeveSerRecusado(String valor) {
        assertThat(Cpf.valido(valor)).isFalse();
        assertThatThrownBy(() -> new Cpf(valor).validado())
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("CPF inválido: " + valor);
    }

    @Test
    void cpfComRestoMenorQueDoisDeveTerDigitoZero() {
        assertThat(Cpf.valido("11144477735")).isTrue();
        assertThat(Cpf.valido("10000003700")).isTrue();
    }

    @Test
    void pisValidoDeveSerNormalizado() {
        assertThat(new PisPasep("120.34567.89-9").validado().getPisPasep()).isEqualTo("12034567899");
        assertThat(PisPasep.valido("17082374656")).isTrue();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1203456789", "11111111111", "12034567898"})
    void pisInvalidoDeveSerRecusado(String valor) {
        assertThat(PisPasep.valido(valor)).isFalse();
        assertThatThrownBy(() -> new PisPasep(valor).validado())
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("PIS/PASEP inválido: " + valor);
    }

    @Test
    void pisComRestoMenorQueDoisDeveTerDigitoZero() {
        assertThat(PisPasep.valido("10000000040")).isTrue();
    }

    @Test
    void informadoDeveConsiderarValorPreenchido() {
        assertThat(new PisPasep("123").informado()).isTrue();
        assertThat(new PisPasep(" ").informado()).isFalse();
        assertThat(new PisPasep().informado()).isFalse();
    }

    @Test
    void settersDevemAlterarValores() {
        Cpf cpf = new Cpf();
        cpf.setCpf("1");
        PisPasep pis = new PisPasep();
        pis.setPisPasep("2");
        Rg rg = new Rg("3");
        rg.setNumero("4");
        rg.setOrgaoEmissor("SSP");
        rg.setUf("DF");
        Contatos contatos = new Contatos();
        contatos.setEmailCorporativo("a@b.com");
        contatos.setEmailPessoal("c@d.com");
        contatos.setCelular("11");
        contatos.setTelefone("22");

        assertThat(cpf.getCpf()).isEqualTo("1");
        assertThat(pis.getPisPasep()).isEqualTo("2");
        assertThat(new Rg().getNumero()).isNull();
        assertThat(rg.getNumero()).isEqualTo("4");
        assertThat(rg.getOrgaoEmissor()).isEqualTo("SSP");
        assertThat(rg.getUf()).isEqualTo("DF");
        assertThat(contatos.getEmailCorporativo()).isEqualTo("a@b.com");
        assertThat(contatos.getEmailPessoal()).isEqualTo("c@d.com");
        assertThat(contatos.getCelular()).isEqualTo("11");
        assertThat(contatos.getTelefone()).isEqualTo("22");
    }

    @Test
    void paginadoDeveExporValores() {
        Paginado<String> paginado = new Paginado<>();
        paginado.setConteudo(java.util.List.of("a"));
        paginado.setPaginaAtual(1);
        paginado.setTotalPaginas(2);
        paginado.setTotalConteudo(3);
        paginado.setTamanhoElementos(4);

        assertThat(paginado.getConteudo()).containsExactly("a");
        assertThat(paginado.getPaginaAtual()).isEqualTo(1);
        assertThat(paginado.getTotalPaginas()).isEqualTo(2);
        assertThat(paginado.getTotalConteudo()).isEqualTo(3);
        assertThat(paginado.getTamanhoElementos()).isEqualTo(4);
    }
}
