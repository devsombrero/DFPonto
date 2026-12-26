package br.com.devsombrero.dfponto.srv.afastamento.application.usecase;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.afastamento.AfastamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.CancelarAfastamentoUseCase;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.BuscarAfastamentoPaginadoUseCase;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.afastamento.BuscarAfastamentoUseCase;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.afastamento.application.usecase.referencia.SincronizarReferenciaUseCase;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.StatusAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.event.TipoEventoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutrosAfastamentoUseCasesTest {

    private static final String ID = AfastamentoFixture.ID;
    private static final String VINCULO = AfastamentoFixture.VINCULO_ID;

    @Mock private AfastamentoPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private BuscarAfastamentoUseCase buscar() {
        return new BuscarAfastamentoUseCase(persistence, logger);
    }

    @Test
    void buscarPorIdEPorVinculo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(AfastamentoFixture.afastamentoSalvo()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        when(persistence.buscarPorVinculoId(VINCULO)).thenReturn(List.of(AfastamentoFixture.afastamentoSalvo()));

        assertThat(buscar().buscarPorId(ID)).isEqualTo(AfastamentoFixture.retornoAfastamento());
        assertThatThrownBy(() -> buscar().buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Afastamento não encontrado: x");
        assertThat(buscar().buscarPorVinculoId(VINCULO)).containsExactly(AfastamentoFixture.retornoAfastamento());
    }

    @Test
    void buscarPaginadoDeveValidarParametros() {
        BuscarAfastamentoPaginadoUseCase useCase = new BuscarAfastamentoPaginadoUseCase(persistence, logger);
        when(persistence.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(AfastamentoFixture.afastamentoSalvo()), 0, 10, 1, 1L));

        assertThat(useCase.buscarPaginado(10, 0).conteudo()).containsExactly(AfastamentoFixture.retornoAfastamento());
        assertThatThrownBy(() -> useCase.buscarPaginado(0, 0)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.buscarPaginado(10, -1)).isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void cancelarDeveAtualizarEPublicar() {
        CancelarAfastamentoUseCase useCase = new CancelarAfastamentoUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(AfastamentoFixture.afastamentoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoAfastamento retorno = useCase.cancelar(ID, " Lançado errado ");

        assertThat(retorno.status()).isEqualTo(StatusAfastamento.CANCELADO);
        assertThat(retorno.motivoCancelamento()).isEqualTo("Lançado errado");
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoAfastamento.AFASTAMENTO_CANCELADO);
    }

    @Test
    void cancelarInvalidoDeveFalhar() {
        CancelarAfastamentoUseCase useCase = new CancelarAfastamentoUseCase(persistence, eventoOutputPort, logger);
        assertThatThrownBy(() -> useCase.cancelar(ID, null)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.cancelar(ID, " "))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Motivo do cancelamento é obrigatório");

        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.cancelar(ID, "m"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Afastamento não encontrado: " + ID);

        when(persistence.buscarPorId("c")).thenReturn(Optional.of(
                AfastamentoFixture.cancelado("c", AfastamentoFixture.INICIO, AfastamentoFixture.FIM)));
        assertThatThrownBy(() -> useCase.cancelar("c", "m"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Afastamento já está cancelado");
        verify(persistence, never()).atualizar(any(), any());
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void sincronizarEValidarReferencias() {
        SincronizarReferenciaUseCase sincronizar = new SincronizarReferenciaUseCase(referencias, logger);
        Referencia inativa = new Referencia(TipoReferencia.VINCULO, "v", "M1", false);
        sincronizar.atualizar(inativa);
        sincronizar.remover(TipoReferencia.VINCULO, "j");
        verify(referencias).salvar(inativa);
        verify(referencias).remover(TipoReferencia.VINCULO, "j");

        when(referencias.buscar(TipoReferencia.VINCULO, "v")).thenReturn(Optional.of(inativa));
        assertThatThrownBy(() -> new ReferenciaValidator(referencias, logger).validarAtiva(TipoReferencia.VINCULO, "v"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: v");
    }
}
