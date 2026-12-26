package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.lancamento.RegistrarLancamentoUseCase;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.TipoEventoBancoHoras;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarLancamentoUseCaseTest {

    @Mock private LancamentoPersistenceOutputPort persistence;
    @Mock private VinculoReplicaOutputPort vinculos;
    @Mock private EventoOutputPort evento;
    @Mock private LoggerOutputPort logger;

    private RegistrarLancamentoUseCase useCase() {
        return new RegistrarLancamentoUseCase(persistence, vinculos, evento, BancoHorasFixture.clock(), logger);
    }

    private void falhaCom(Class<? extends RuntimeException> tipoErro, String mensagem,
                          String vinculoId, LocalDate data, TipoLancamento tipo, Integer minutos, String justificativa) {
        assertThatThrownBy(() -> useCase().registrar(vinculoId, data, tipo, minutos, justificativa))
                .isInstanceOf(tipoErro)
                .hasMessage(mensagem);
    }

    @Test
    void camposObrigatoriosDevemSerValidados() {
        String obrigatorios = "Vínculo, data, tipo, minutos e justificativa são obrigatórios";
        TipoLancamento ajuste = TipoLancamento.AJUSTE;
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, null, DATA, ajuste, 10, "j");
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, " ", DATA, ajuste, 10, "j");
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, VINCULO_ID, null, ajuste, 10, "j");
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, VINCULO_ID, DATA, null, 10, "j");
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, VINCULO_ID, DATA, ajuste, null, "j");
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, VINCULO_ID, DATA, ajuste, 10, null);
        falhaCom(RequisicaoInvalidaException.class, obrigatorios, VINCULO_ID, DATA, ajuste, 10, " ");
        falhaCom(EntidadeUnprocessableException.class, "Lançamentos manuais devem ser AJUSTE, COMPENSACAO ou PAGAMENTO",
                VINCULO_ID, DATA, TipoLancamento.CREDITO, 10, "j");
        falhaCom(RequisicaoInvalidaException.class, "Minutos do ajuste não podem ser zero", VINCULO_ID, DATA, ajuste, 0, "j");
        falhaCom(RequisicaoInvalidaException.class, "Minutos de PAGAMENTO devem ser positivos",
                VINCULO_ID, DATA, TipoLancamento.PAGAMENTO, 0, "j");
        falhaCom(RequisicaoInvalidaException.class, "Minutos de COMPENSACAO devem ser positivos",
                VINCULO_ID, DATA, TipoLancamento.COMPENSACAO, -5, "j");
        falhaCom(EntidadeUnprocessableException.class, "A data do lançamento não pode ser futura",
                VINCULO_ID, BancoHorasFixture.HOJE.plusDays(1), ajuste, 10, "j");
        verify(persistence, never()).salvar(any());
    }

    @Test
    void vinculoDeveExistirEEstarAtivo() {
        when(vinculos.buscar("ausente")).thenReturn(Optional.empty());
        when(vinculos.buscar("inativo")).thenReturn(Optional.of(new VinculoReplica("inativo", false)));

        falhaCom(EntidadeUnprocessableException.class, "Vínculo não encontrado ou inativo: ausente",
                "ausente", DATA, TipoLancamento.AJUSTE, 10, "j");
        falhaCom(EntidadeUnprocessableException.class, "Vínculo não encontrado ou inativo: inativo",
                "inativo", DATA, TipoLancamento.AJUSTE, 10, "j");
    }

    @Test
    void compensacaoEPagamentoNaoPodemPassarDoSaldo() {
        when(vinculos.buscar(VINCULO_ID)).thenReturn(Optional.of(BancoHorasFixture.vinculo()));
        when(persistence.saldo(VINCULO_ID)).thenReturn(30L, -40L);

        falhaCom(EntidadeUnprocessableException.class, "Saldo insuficiente: 30 minutos disponíveis",
                VINCULO_ID, DATA, TipoLancamento.COMPENSACAO, 31, "j");
        falhaCom(EntidadeUnprocessableException.class, "Saldo insuficiente: 0 minutos disponíveis",
                VINCULO_ID, DATA, TipoLancamento.PAGAMENTO, 1, "j");
    }

    @Test
    void lancamentoValidoDeveSerSalvoEPublicado() {
        when(vinculos.buscar(VINCULO_ID)).thenReturn(Optional.of(BancoHorasFixture.vinculo()));
        when(persistence.saldo(VINCULO_ID)).thenReturn(30L);
        when(persistence.salvar(any())).thenAnswer(inv -> {
            Lancamento novo = inv.getArgument(0);
            return new Lancamento("novo", novo.vinculoId(), novo.data(), novo.tipo(), novo.minutos(), novo.origem(),
                    novo.apuracaoId(), novo.justificativa(), novo.dataRegistro());
        });

        RetornoLancamento ajuste = useCase().registrar(VINCULO_ID, DATA, TipoLancamento.AJUSTE, -10, "Correção");
        RetornoLancamento compensacao = useCase().registrar(VINCULO_ID, DATA, TipoLancamento.COMPENSACAO, 30, "Folga");

        assertThat(ajuste.minutos()).isEqualTo(-10);
        assertThat(compensacao.minutos()).isEqualTo(-30);
        assertThat(compensacao.dataRegistro()).isEqualTo(BancoHorasFixture.AGORA);
        ArgumentCaptor<Evento<?>> publicado = ArgumentCaptor.forClass(Evento.class);
        verify(evento, times(2)).publicar(publicado.capture());
        assertThat(publicado.getValue().tipo()).isEqualTo(TipoEventoBancoHoras.LANCAMENTO_REGISTRADO);
        assertThat(publicado.getValue().id()).isEqualTo("novo");
    }
}
