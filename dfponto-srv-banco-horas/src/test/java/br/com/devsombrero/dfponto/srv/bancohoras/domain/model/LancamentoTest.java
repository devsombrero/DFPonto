package br.com.devsombrero.dfponto.srv.bancohoras.domain.model;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.OrigemLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture;
import org.junit.jupiter.api.Test;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.AGORA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.APURACAO_ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;

class LancamentoTest {

    @Test
    void automaticoDeveSerCreditoOuDebitoPeloSinal() {
        Lancamento credito = Lancamento.automatico(APURACAO_ID, VINCULO_ID, DATA, 30, AGORA);
        Lancamento debito = Lancamento.automatico(APURACAO_ID, VINCULO_ID, DATA, -480, AGORA);

        assertThat(credito.id()).isEqualTo(BancoHorasFixture.ID_AUTOMATICO);
        assertThat(credito.tipo()).isEqualTo(TipoLancamento.CREDITO);
        assertThat(credito.origem()).isEqualTo(OrigemLancamento.AUTOMATICA);
        assertThat(credito.automatico()).isTrue();
        assertThat(debito.tipo()).isEqualTo(TipoLancamento.DEBITO);
        assertThat(debito.minutos()).isEqualTo(-480);
    }

    @Test
    void manualDeveDebitarCompensacaoEPagamento() {
        Lancamento ajuste = Lancamento.manual(VINCULO_ID, DATA, TipoLancamento.AJUSTE, -20, " Correção ", AGORA);
        Lancamento pagamento = Lancamento.manual(VINCULO_ID, DATA, TipoLancamento.PAGAMENTO, 60, "Folha", AGORA);

        assertThat(ajuste.minutos()).isEqualTo(-20);
        assertThat(ajuste.justificativa()).isEqualTo("Correção");
        assertThat(ajuste.id()).isNull();
        assertThat(ajuste.automatico()).isFalse();
        assertThat(pagamento.minutos()).isEqualTo(-60);
    }

    @Test
    void tiposDevemIndicarUsoManualEConsumoDeSaldo() {
        assertThat(TipoLancamento.CREDITO.manual()).isFalse();
        assertThat(TipoLancamento.DEBITO.manual()).isFalse();
        assertThat(TipoLancamento.AJUSTE.manual()).isTrue();
        assertThat(TipoLancamento.COMPENSACAO.manual()).isTrue();
        assertThat(TipoLancamento.PAGAMENTO.manual()).isTrue();
        assertThat(TipoLancamento.AJUSTE.consomeSaldo()).isFalse();
        assertThat(TipoLancamento.COMPENSACAO.consomeSaldo()).isTrue();
        assertThat(TipoLancamento.PAGAMENTO.consomeSaldo()).isTrue();
    }
}
