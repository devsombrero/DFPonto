package br.com.devsombrero.dfponto.srv.ferias.application.usecase;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.AtualizarFeriasUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.CadastrarFeriasUseCase;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias.FeriasValidator;
import br.com.devsombrero.dfponto.srv.ferias.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarFeriasUseCaseTest {

    @Mock private FeriasPersistenceOutputPort persistence;
    @Mock private ReferenciaPersistenceOutputPort referencias;
    @Mock private EventoOutputPort eventoOutputPort;
    @Mock private LoggerOutputPort logger;

    private void vinculoAtivo() {
        when(referencias.buscar(TipoReferencia.VINCULO, FeriasFixture.VINCULO_ID))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.VINCULO, FeriasFixture.VINCULO_ID, "M1", true)));
    }

    private static Ferias ferias(String id, String inicio, int dias, int abono) {
        return FeriasFixture.ferias(id, LocalDate.parse(inicio), dias, abono);
    }

    private CadastrarFeriasUseCase useCase() {
        return new CadastrarFeriasUseCase(persistence, new ReferenciaValidator(referencias, logger),
                new FeriasValidator(persistence), eventoOutputPort, logger);
    }

    @Test
    void cadastrarDeveSalvarEPublicar() {
        vinculoAtivo();
        when(persistence.buscarPorVinculoId(FeriasFixture.VINCULO_ID)).thenReturn(List.of(
                FeriasFixture.canceladas("cancelada", FeriasFixture.INICIO, 20)));
        when(persistence.salvar(FeriasFixture.feriasNovas())).thenReturn(FeriasFixture.feriasSalvas());

        RetornoFerias retorno = useCase().cadastrar(FeriasFixture.feriasNovas());

        assertThat(retorno).isEqualTo(FeriasFixture.retornoFerias());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoFerias.FERIAS_PROGRAMADAS);
        assertThat(captor.getValue().id()).isEqualTo(FeriasFixture.ID);
    }

    @Test
    void abonoAusenteDeveSerZero() {
        vinculoAtivo();
        when(persistence.buscarPorVinculoId(FeriasFixture.VINCULO_ID)).thenReturn(List.of());
        Ferias esperado = new Ferias(FeriasFixture.VINCULO_ID, FeriasFixture.AQUISITIVO, FeriasFixture.INICIO, 30, 0, null);
        when(persistence.salvar(esperado)).thenReturn(FeriasFixture.feriasSalvas());

        useCase().cadastrar(new Ferias(FeriasFixture.VINCULO_ID, FeriasFixture.AQUISITIVO, FeriasFixture.INICIO, 30, null, null));

        verify(persistence).salvar(esperado);
    }

    @Test
    void requisicaoNulaDeveLancar400() {
        assertThatThrownBy(() -> useCase().cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Férias não podem ser nulas");
        verifyNoInteractions(persistence, referencias, eventoOutputPort);
    }

    @Test
    void periodoInvalidoDeveLancar422() {
        Ferias ferias = new Ferias(FeriasFixture.VINCULO_ID, FeriasFixture.AQUISITIVO, LocalDate.parse("2025-12-01"), 10, 0, null);
        assertThatThrownBy(() -> useCase().cadastrar(ferias))
                .isInstanceOf(EntidadeUnprocessableException.class);
        verifyNoInteractions(persistence, referencias);
    }

    @Test
    void vinculoIndisponivelDeveLancar422() {
        when(referencias.buscar(TipoReferencia.VINCULO, FeriasFixture.VINCULO_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase().cadastrar(FeriasFixture.feriasNovas()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado ou inativo: " + FeriasFixture.VINCULO_ID);
        verify(persistence, never()).salvar(any());
    }
}
