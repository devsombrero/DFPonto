package br.com.devsombrero.dfponto.srv.afastamento.application.usecase;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.CadastrarAfastamentoUseCase;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.SobreposicaoAfastamentoValidator;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.TipoEventoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarAfastamentoUseCaseTest {

    @Mock private AfastamentoPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private CadastrarAfastamentoUseCase useCase() {
        return new CadastrarAfastamentoUseCase(persistence, new ReferenciaValidator(referencias, logger),
                new SobreposicaoAfastamentoValidator(persistence), eventoOutputPort, logger);
    }

    private void referenciasAtivas() {
        when(referencias.buscar(TipoReferencia.VINCULO, AfastamentoFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, AfastamentoFixture.VINCULO_ID, "M1", true)));
    }

    @Test
    void cadastrarDeveSalvarEPublicar() {
        referenciasAtivas();
        when(persistence.buscarPorVinculoId(AfastamentoFixture.VINCULO_ID)).thenReturn(List.of(
                AfastamentoFixture.afastamento("antigo", TipoAfastamento.OUTROS, LocalDate.parse("2025-01-01"), LocalDate.parse("2026-01-04")),
                AfastamentoFixture.cancelado("cancelado", AfastamentoFixture.INICIO, AfastamentoFixture.FIM)));
        when(persistence.salvar(AfastamentoFixture.afastamentoNovo())).thenReturn(AfastamentoFixture.afastamentoSalvo());

        RetornoAfastamento retorno = useCase().cadastrar(AfastamentoFixture.afastamentoNovo());

        assertThat(retorno).isEqualTo(AfastamentoFixture.retornoAfastamento());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoAfastamento.AFASTAMENTO_REGISTRADO);
        assertThat(captor.getValue().id()).isEqualTo(AfastamentoFixture.ID);
    }

    @Test
    void requisicaoNulaDeveLancar400() {
        assertThatThrownBy(() -> useCase().cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Afastamento não pode ser nulo");
        verifyNoInteractions(persistence, referencias, eventoOutputPort);
    }

    @Test
    void periodoInvalidoDeveLancar422() {
        Afastamento afastamento = new Afastamento(AfastamentoFixture.VINCULO_ID, TipoAfastamento.OUTROS,
                AfastamentoFixture.INICIO, AfastamentoFixture.INICIO.minusDays(1), null, null);
        assertThatThrownBy(() -> useCase().cadastrar(afastamento))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verifyNoInteractions(persistence, referencias);
    }

    @Test
    void vinculoIndisponivelDeveLancar422() {
        when(referencias.buscar(TipoReferencia.VINCULO, AfastamentoFixture.VINCULO_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().cadastrar(AfastamentoFixture.afastamentoNovo()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: " + AfastamentoFixture.VINCULO_ID);
        verify(persistence, never()).salvar(any());
    }

    @Test
    void periodoSobrepostoDeveLancar422() {
        referenciasAtivas();
        when(persistence.buscarPorVinculoId(AfastamentoFixture.VINCULO_ID)).thenReturn(List.of(
                AfastamentoFixture.afastamento("outro", TipoAfastamento.AUXILIO_DOENCA, LocalDate.parse("2025-06-01"), null)));
        assertThatThrownBy(() -> useCase().cadastrar(AfastamentoFixture.afastamentoNovo()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O período informado se sobrepõe a outro afastamento ativo do vínculo");
        verify(persistence, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }
}
