package br.com.devsombrero.dfponto.srv.vinculo.domain.model;

import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VinculoTest {

    private static final LocalDate ADMISSAO = VinculoFixture.ADMISSAO;

    private static Vinculo contrato(TipoContrato tipo, LocalDate fim) {
        return new Vinculo("t", "e", "c", "d", "m", tipo, ADMISSAO, fim, BigDecimal.TEN, 2640, null);
    }

    @Test
    void comStatusDeveManterDemaisCampos() {
        Vinculo vinculo = VinculoFixture.vinculoSalvo().comStatus(StatusVinculo.AFASTADO);
        assertThat(vinculo.status()).isEqualTo(StatusVinculo.AFASTADO);
        assertThat(vinculo.id()).isEqualTo(VinculoFixture.ID);
        assertThat(vinculo.matricula()).isEqualTo(VinculoFixture.MATRICULA);
    }

    @Test
    void mesclarSemValoresDeveManterTudo() {
        Vinculo atual = VinculoFixture.vinculoSalvo();
        assertThat(atual.mesclar(VinculoFixture.alteracao())).isEqualTo(atual);
    }

    @Test
    void mesclarDeveTrocarCamposInformadosMasNaoTrabalhadorNemEmpresa() {
        Vinculo alteracao = new Vinculo("outro", "outra", "c2", "d2", "M2", TipoContrato.EXPERIENCIA,
                ADMISSAO.plusDays(1), ADMISSAO.plusDays(30), BigDecimal.ONE, 1200, StatusVinculo.AFASTADO);

        Vinculo novo = VinculoFixture.vinculoSalvo().mesclar(alteracao);

        assertThat(novo.trabalhadorId()).isEqualTo(VinculoFixture.TRABALHADOR_ID);
        assertThat(novo.empresaId()).isEqualTo(VinculoFixture.EMPRESA_ID);
        assertThat(novo.cargoId()).isEqualTo("c2");
        assertThat(novo.departamentoId()).isEqualTo("d2");
        assertThat(novo.matricula()).isEqualTo("M2");
        assertThat(novo.tipoContrato()).isEqualTo(TipoContrato.EXPERIENCIA);
        assertThat(novo.dataAdmissao()).isEqualTo(ADMISSAO.plusDays(1));
        assertThat(novo.dataFimPrevista()).isEqualTo(ADMISSAO.plusDays(30));
        assertThat(novo.salario()).isEqualTo(BigDecimal.ONE);
        assertThat(novo.cargaHorariaSemanal()).isEqualTo(1200);
        assertThat(novo.status()).isEqualTo(StatusVinculo.AFASTADO);
    }

    @Test
    void desligarDeveRegistrarDemissao() {
        Vinculo desligado = VinculoFixture.vinculoSalvo().desligar(ADMISSAO.plusDays(10), "Pedido de demissão");
        assertThat(desligado.status()).isEqualTo(StatusVinculo.DESLIGADO);
        assertThat(desligado.dataDemissao()).isEqualTo(ADMISSAO.plusDays(10));
        assertThat(desligado.motivoDesligamento()).isEqualTo("Pedido de demissão");
        assertThat(desligado.id()).isEqualTo(VinculoFixture.ID);
    }

    @Test
    void contratosSemPrazoNaoExigemDataFim() {
        for (TipoContrato tipo : new TipoContrato[]{
                TipoContrato.INDETERMINADO, TipoContrato.INTERMITENTE, TipoContrato.APRENDIZ}) {
            assertThatCode(() -> contrato(tipo, null).validarContrato()).doesNotThrowAnyException();
        }
    }

    @Test
    void contratosComPrazoDentroDoLimiteSaoValidos() {
        assertThatCode(() -> contrato(TipoContrato.EXPERIENCIA, ADMISSAO.plusDays(89)).validarContrato())
                .doesNotThrowAnyException();
        assertThatCode(() -> contrato(TipoContrato.DETERMINADO, ADMISSAO.plusYears(2).minusDays(1))
                .validarContrato()).doesNotThrowAnyException();
    }

    @Test
    void contratoComPrazoSemDataFimDeveLancar422() {
        assertThatThrownBy(() -> contrato(TipoContrato.DETERMINADO, null).validarContrato())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim prevista é obrigatória para contrato DETERMINADO");
    }

    @Test
    void dataFimNaoPosteriorAAdmissaoDeveLancar422() {
        assertThatThrownBy(() -> contrato(TipoContrato.EXPERIENCIA, ADMISSAO).validarContrato())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim prevista deve ser posterior à data de admissão");
    }

    @Test
    void contratoAcimaDoPrazoMaximoDeveLancar422() {
        assertThatThrownBy(() -> contrato(TipoContrato.EXPERIENCIA, ADMISSAO.plusDays(90)).validarContrato())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Contrato EXPERIENCIA deve terminar até " + ADMISSAO.plusDays(89));
        assertThatThrownBy(() -> contrato(TipoContrato.DETERMINADO, ADMISSAO.plusYears(2)).validarContrato())
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Contrato DETERMINADO deve terminar até " + ADMISSAO.plusYears(2).minusDays(1));
    }

    @Test
    void tipoReferenciaDeveMontarMensagem() {
        assertThat(TipoReferencia.EMPRESA.mensagemIndisponivel("1"))
                .isEqualTo("Empresa não encontrada ou inativa: 1");
        assertThat(TipoReferencia.TRABALHADOR.mensagemIndisponivel("2"))
                .isEqualTo("Trabalhador não encontrado ou inativo: 2");
    }
}
