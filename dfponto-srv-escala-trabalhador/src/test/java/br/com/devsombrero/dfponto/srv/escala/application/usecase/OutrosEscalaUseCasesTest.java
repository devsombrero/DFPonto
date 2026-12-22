package br.com.devsombrero.dfponto.srv.escala.application.usecase;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.escala.EscalaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.ApagarEscalaUseCase;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.BuscarEscalaPaginadoUseCase;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.escala.BuscarEscalaUseCase;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.escala.application.usecase.referencia.SincronizarReferenciaUseCase;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutrosEscalaUseCasesTest {

    private static final String ID = EscalaFixture.ID;
    private static final String VINCULO = EscalaFixture.VINCULO_ID;

    @Mock private EscalaPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private BuscarEscalaUseCase buscar() {
        return new BuscarEscalaUseCase(persistence, logger);
    }

    @Test
    void buscarPorIdEPorVinculo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EscalaFixture.escalaSalva()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        when(persistence.buscarPorVinculoId(VINCULO)).thenReturn(List.of(EscalaFixture.escalaSalva()));

        assertThat(buscar().buscarPorId(ID)).isEqualTo(EscalaFixture.retornoEscala());
        assertThatThrownBy(() -> buscar().buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Escala não encontrada: x");
        assertThat(buscar().buscarPorVinculoId(VINCULO)).containsExactly(EscalaFixture.retornoEscala());
    }

    @Test
    void buscarVigenteDeveUsarDataOuHoje() {
        LocalDate fimAntiga = EscalaFixture.INICIO.minusDays(1);
        when(persistence.buscarPorVinculoId(VINCULO)).thenReturn(List.of(
                EscalaFixture.escalaSalva(), EscalaFixture.escala("antiga", LocalDate.parse("2025-01-01"), fimAntiga)));

        assertThat(buscar().buscarVigente(VINCULO, LocalDate.parse("2025-03-01")).id()).isEqualTo("antiga");
        assertThat(buscar().buscarVigente(VINCULO, null).id()).isEqualTo(ID);
        assertThatThrownBy(() -> buscar().buscarVigente(VINCULO, LocalDate.parse("2024-12-31")))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Nenhuma escala vigente para o vínculo " + VINCULO + " em 2024-12-31");
    }

    @Test
    void buscarPaginadoDeveValidarParametros() {
        BuscarEscalaPaginadoUseCase useCase = new BuscarEscalaPaginadoUseCase(persistence, logger);
        when(persistence.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(EscalaFixture.escalaSalva()), 0, 10, 1, 1L));

        assertThat(useCase.buscarPaginado(10, 0).conteudo()).containsExactly(EscalaFixture.retornoEscala());
        assertThatThrownBy(() -> useCase.buscarPaginado(0, 0)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.buscarPaginado(10, -1)).isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void apagarDeveRemoverEPublicar() {
        ApagarEscalaUseCase useCase = new ApagarEscalaUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EscalaFixture.escalaSalva()));

        useCase.apagar(ID);

        verify(persistence).deletar(ID);
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoEscala.ESCALA_REMOVIDA);
    }

    @Test
    void apagarInexistenteDeveLancar404() {
        ApagarEscalaUseCase useCase = new ApagarEscalaUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.apagar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Escala não encontrada: " + ID);
        verify(persistence, never()).deletar(ID);
    }

    @Test
    void sincronizarEValidarReferencias() {
        SincronizarReferenciaUseCase sincronizar = new SincronizarReferenciaUseCase(referencias, logger);
        Referencia inativa = new Referencia(TipoReferencia.VINCULO, "v", "M1", false);
        sincronizar.atualizar(inativa);
        sincronizar.remover(TipoReferencia.JORNADA, "j");
        verify(referencias).salvar(inativa);
        verify(referencias).remover(TipoReferencia.JORNADA, "j");

        when(referencias.buscar(TipoReferencia.VINCULO, "v")).thenReturn(Optional.of(inativa));
        assertThatThrownBy(() -> new ReferenciaValidator(referencias, logger).validarAtiva(TipoReferencia.VINCULO, "v"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: v");
    }
}
