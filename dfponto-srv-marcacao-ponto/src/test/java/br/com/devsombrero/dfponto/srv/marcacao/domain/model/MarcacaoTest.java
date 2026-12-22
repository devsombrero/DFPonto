package br.com.devsombrero.dfponto.srv.marcacao.domain.model;

import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MarcacaoTest {

    private static final LocalDateTime AGORA = MarcacaoFixture.AGORA;

    private static Marcacao marcacao(LocalDateTime dataHora, OrigemMarcacao origem, String justificativa) {
        return new Marcacao(MarcacaoFixture.VINCULO_ID, dataHora, origem, justificativa);
    }

    @Test
    void normalizadaDeveDescartarSegundos() {
        Marcacao marcacao = marcacao(LocalDateTime.of(2026, 1, 10, 8, 30, 45, 123), OrigemMarcacao.WEB, null).normalizada();

        assertThat(marcacao.dataHora()).isEqualTo(MarcacaoFixture.DATA_HORA);
        assertThat(marcacao.origem()).isEqualTo(OrigemMarcacao.WEB);
    }

    @Test
    void validarRegistroDeveAceitarAteUmMinutoNoFuturo() {
        assertThatCode(() -> marcacao(AGORA.plusMinutes(1), OrigemMarcacao.REP, null).validarRegistro(AGORA))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> marcacao(AGORA.plusMinutes(2), OrigemMarcacao.REP, null).validarRegistro(AGORA))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A marcação não pode estar no futuro");
    }

    @Test
    void ajusteDeveExigirJustificativa() {
        String mensagem = "Marcação de AJUSTE exige justificativa";
        assertThatThrownBy(() -> marcacao(AGORA, OrigemMarcacao.AJUSTE, null).validarRegistro(AGORA))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> marcacao(AGORA, OrigemMarcacao.AJUSTE, " ").validarRegistro(AGORA))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
        assertThatCode(() -> marcacao(AGORA, OrigemMarcacao.AJUSTE, "Esqueceu de bater").validarRegistro(AGORA))
                .doesNotThrowAnyException();
    }

    @Test
    void registradaDeveDefinirNsrEStatusValida() {
        Marcacao registrada = MarcacaoFixture.marcacaoNova().registrada(7);

        assertThat(registrada.nsr()).isEqualTo(7L);
        assertThat(registrada.status()).isEqualTo(StatusMarcacao.VALIDA);
        assertThat(registrada.motivoDesconsideracao()).isNull();
    }

    @Test
    void desconsideradaDeveManterJustificativaOriginal() {
        Marcacao ajuste = new Marcacao(MarcacaoFixture.ID, MarcacaoFixture.VINCULO_ID, MarcacaoFixture.DATA_HORA,
                OrigemMarcacao.AJUSTE, 2L, StatusMarcacao.VALIDA, "Original", null, MarcacaoFixture.REGISTRO);

        Marcacao desconsiderada = ajuste.desconsiderada("Duplicada");

        assertThat(desconsiderada.status()).isEqualTo(StatusMarcacao.DESCONSIDERADA);
        assertThat(desconsiderada.justificativa()).isEqualTo("Original");
        assertThat(desconsiderada.motivoDesconsideracao()).isEqualTo("Duplicada");
        assertThat(desconsiderada.nsr()).isEqualTo(2L);
        assertThatThrownBy(() -> desconsiderada.desconsiderada("De novo"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A marcação já foi desconsiderada");
    }

    @Test
    void desconsiderarSemJustificativaDeveLancar422() {
        String mensagem = "Justificativa é obrigatória para desconsiderar a marcação";
        Marcacao salva = MarcacaoFixture.marcacaoSalva();
        assertThatThrownBy(() -> salva.desconsiderada(null))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> salva.desconsiderada(""))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
    }
}
