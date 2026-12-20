package br.com.devsombrero.dfponto.srv.vinculo.application.usecase;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.referencia.SincronizarReferenciaUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo.ApagarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo.BuscarVinculoPaginadoUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo.BuscarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo.DesligarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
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
class OutrosVinculoUseCasesTest {

    private static final String ID = VinculoFixture.ID;
    private static final LocalDate DEMISSAO = VinculoFixture.ADMISSAO.plusMonths(6);

    @Mock
    private VinculoPersistenceOutputPort persistence;

    @Mock
    private ReferenciaPersistenceOutputPort referencias;

    @Mock
    private EventoOutputPort eventoOutputPort;

    @Mock
    private LoggerOutputPort logger;

    @SuppressWarnings("unchecked")
    private Evento<RetornoVinculo> eventoPublicado() {
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        return (Evento<RetornoVinculo>) captor.getValue();
    }

    @Test
    void desligarDeveRegistrarDemissaoEPublicar() {
        DesligarVinculoUseCase useCase = new DesligarVinculoUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoVinculo retorno = useCase.desligar(ID, DEMISSAO, "Pedido de demissão");

        assertThat(retorno.status()).isEqualTo(StatusVinculo.DESLIGADO);
        assertThat(retorno.dataDemissao()).isEqualTo(DEMISSAO);
        assertThat(eventoPublicado().tipo()).isEqualTo(TipoEventoVinculo.VINCULO_DESLIGADO);
    }

    @Test
    void desligarNaMesmaDataDaAdmissaoEhPermitido() {
        DesligarVinculoUseCase useCase = new DesligarVinculoUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));
        assertThatCode(() -> useCase.desligar(ID, VinculoFixture.ADMISSAO, "Fim")).doesNotThrowAnyException();
    }

    @Test
    void desligarInvalidoDeveSerRecusado() {
        DesligarVinculoUseCase useCase = new DesligarVinculoUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.desligar("x", DEMISSAO, "m"))
                .isInstanceOf(EntidadeNotFoundException.class);

        when(persistence.buscarPorId(ID))
                .thenReturn(Optional.of(VinculoFixture.vinculoComStatus(StatusVinculo.DESLIGADO)));
        assertThatThrownBy(() -> useCase.desligar(ID, DEMISSAO, "m"))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage("O vínculo já está desligado");

        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        assertThatThrownBy(() -> useCase.desligar(ID, VinculoFixture.ADMISSAO.minusDays(1), "m"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A data de demissão não pode ser anterior à data de admissão");
        verify(persistence, never()).atualizar(any(), any());
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void apagarDevePublicarRemocao() {
        ApagarVinculoUseCase useCase = new ApagarVinculoUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));

        useCase.apagar(ID);

        verify(persistence).deletar(ID);
        Evento<RetornoVinculo> evento = eventoPublicado();
        assertThat(evento.tipo()).isEqualTo(TipoEventoVinculo.VINCULO_REMOVIDO);
        assertThat(evento.dados()).isEqualTo(VinculoFixture.retornoVinculo());
    }

    @Test
    void apagarInexistenteDeveLancar404() {
        ApagarVinculoUseCase useCase = new ApagarVinculoUseCase(persistence, eventoOutputPort, logger);
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.apagar("x")).isInstanceOf(EntidadeNotFoundException.class);
        verify(persistence, never()).deletar(any());
    }

    @Test
    void buscasDevemConverterResultados() {
        BuscarVinculoUseCase useCase = new BuscarVinculoUseCase(persistence, logger);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        when(persistence.buscarPorTrabalhadorId(VinculoFixture.TRABALHADOR_ID))
                .thenReturn(List.of(VinculoFixture.vinculoSalvo()));

        assertThat(useCase.buscarPorId(ID)).isEqualTo(VinculoFixture.retornoVinculo());
        assertThat(useCase.buscarPorTrabalhadorId(VinculoFixture.TRABALHADOR_ID))
                .containsExactly(VinculoFixture.retornoVinculo());
        assertThatThrownBy(() -> useCase.buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Vínculo não encontrado: x");
    }

    @Test
    void buscaPaginadaDeveValidarParametros() {
        BuscarVinculoPaginadoUseCase useCase = new BuscarVinculoPaginadoUseCase(persistence, logger);
        when(persistence.buscarPaginado(10, 0))
                .thenReturn(new Paginado<>(List.of(VinculoFixture.vinculoSalvo()), 0, 10, 1, 1L));

        assertThat(useCase.buscarPaginado(10, 0).conteudo()).containsExactly(VinculoFixture.retornoVinculo());
        assertThatThrownBy(() -> useCase.buscarPaginado(0, 0)).isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> useCase.buscarPaginado(10, -1)).isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void validadorDeveAceitarSomenteReferenciasAtivas() {
        ReferenciaValidator validator = new ReferenciaValidator(referencias, logger);
        when(referencias.buscar(TipoReferencia.CARGO, "1"))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.CARGO, "1", "Analista", true)));
        when(referencias.buscar(TipoReferencia.CARGO, "2"))
                .thenReturn(Optional.of(new Referencia(TipoReferencia.CARGO, "2", "Antigo", false)));
        when(referencias.buscar(TipoReferencia.EMPRESA, "3")).thenReturn(Optional.empty());

        assertThatCode(() -> validator.validarAtiva(TipoReferencia.CARGO, "1")).doesNotThrowAnyException();
        assertThatThrownBy(() -> validator.validarAtiva(TipoReferencia.CARGO, "2"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Cargo não encontrado ou inativo: 2");
        assertThatThrownBy(() -> validator.validarAtiva(TipoReferencia.EMPRESA, "3"))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Empresa não encontrada ou inativa: 3");
    }

    @Test
    void sincronizacaoDeveDelegarParaPersistencia() {
        SincronizarReferenciaUseCase useCase = new SincronizarReferenciaUseCase(referencias, logger);
        Referencia referencia = new Referencia(TipoReferencia.DEPARTAMENTO, "1", "TI", true);

        useCase.atualizar(referencia);
        useCase.remover(TipoReferencia.DEPARTAMENTO, "1");

        verify(referencias).salvar(referencia);
        verify(referencias).remover(TipoReferencia.DEPARTAMENTO, "1");
    }
}
