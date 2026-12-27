package br.com.devsombrero.dfponto.srv.ferias.application.usecase;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.CancelarFeriasUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.BuscarFeriasPaginadoUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.BuscarFeriasUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.referencia.SincronizarReferenciaUseCase;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.StatusFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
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
class OutrosFeriasUseCasesTest {

    private static final String ID = FeriasFixture.ID;
    private static final String VINCULO = FeriasFixture.VINCULO_ID;

    @Mock private FeriasPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private BuscarFeriasUseCase buscar() {
        return new BuscarFeriasUseCase(persistence, logger);
    }

    @Test
    void buscarPorIdEPorVinculo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(FeriasFixture.feriasSalvas()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        when(persistence.buscarPorVinculoId(VINCULO)).thenReturn(List.of(FeriasFixture.feriasSalvas()));

        assertThat(buscar().buscarPorId(ID)).isEqualTo(FeriasFixture.retornoFerias());
        assertThatThrownBy(() -> buscar().buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Férias não encontradas: x");
        assertThat(buscar().buscarPorVinculoId(VINCULO)).containsExactly(FeriasFixture.retornoFerias());
    }

    @Test
    void buscarPaginadoDeveValidarParametros() {
        BuscarFeriasPaginadoUseCase useCase = new BuscarFeriasPaginadoUseCase(persistence, logger);
        when(persistence.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(FeriasFixture.feriasSalvas()), 0, 10, 1, 1L));

        assertThat(useCase.buscarPaginado(10, 0).conteudo()).containsExactly(FeriasFixture.retornoFerias());
        assertThatThrownBy(() -> useCase.buscarPaginado(0, 0)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.buscarPaginado(10, -1)).isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void cancelarDeveAtualizarEPublicar() {
        CancelarFeriasUseCase useCase = new CancelarFeriasUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(FeriasFixture.feriasSalvas()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoFerias retorno = useCase.cancelar(ID, " Lançado errado ");

        assertThat(retorno.status()).isEqualTo(StatusFerias.CANCELADA);
        assertThat(retorno.motivoCancelamento()).isEqualTo("Lançado errado");
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoFerias.FERIAS_CANCELADAS);
    }

    @Test
    void cancelarInvalidoDeveFalhar() {
        CancelarFeriasUseCase useCase = new CancelarFeriasUseCase(persistence, eventoOutputPort, logger);
        assertThatThrownBy(() -> useCase.cancelar(ID, null)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.cancelar(ID, " "))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Motivo do cancelamento é obrigatório");

        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.cancelar(ID, "m"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Férias não encontradas: " + ID);

        when(persistence.buscarPorId("c")).thenReturn(Optional.of(
                FeriasFixture.canceladas("c", FeriasFixture.INICIO, 20)));
        assertThatThrownBy(() -> useCase.cancelar("c", "m"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Férias já estão canceladas");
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
