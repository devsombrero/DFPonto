package br.com.devsombrero.dfponto.srv.vinculo.application.usecase;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo.AtualizarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarVinculoUseCaseTest {

    private static final String ID = VinculoFixture.ID;
    private static final String EMP = VinculoFixture.EMPRESA_ID;
    private static final String TRAB = VinculoFixture.TRABALHADOR_ID;

    @Mock
    private VinculoPersistenceOutputPort persistence;

    @Mock
    private ReferenciaValidator referenciaValidator;

    @Mock
    private EventoOutputPort eventoOutputPort;

    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private AtualizarVinculoUseCase useCase;

    private static Vinculo alteracao(String cargo, String dep, String matricula, StatusVinculo status) {
        return new Vinculo(null, null, cargo, dep, matricula, null, null, null, null, null, status);
    }

    @Test
    void semMudancaDeReferenciasNaoValidaNemConsultaDuplicidade() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoVinculo retorno = useCase.atualizar(ID, alteracao(null, null, null, StatusVinculo.ATIVO));

        assertThat(retorno).isEqualTo(VinculoFixture.retornoVinculo());
        verifyNoInteractions(referenciaValidator);
        verify(persistence, never()).existeMatricula(any(), any(), any());
        verify(persistence, never()).existeVinculoAtivo(any(), any(), any());
        verify(eventoOutputPort).publicar(any());
    }

    @Test
    void afastarNaoConsultaVinculoAtivo() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoVinculo retorno = useCase.atualizar(ID, alteracao(null, null, null, StatusVinculo.AFASTADO));

        assertThat(retorno.status()).isEqualTo(StatusVinculo.AFASTADO);
        verify(persistence, never()).existeVinculoAtivo(any(), any(), any());
    }

    @Test
    void mudancasDevemValidarReferenciasMatriculaEReativacao() {
        when(persistence.buscarPorId(ID))
                .thenReturn(Optional.of(VinculoFixture.vinculoComStatus(StatusVinculo.AFASTADO)));
        when(persistence.atualizar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        RetornoVinculo retorno = useCase.atualizar(ID, alteracao("c2", "d2", "M2", StatusVinculo.ATIVO));

        assertThat(retorno.cargoId()).isEqualTo("c2");
        assertThat(retorno.status()).isEqualTo(StatusVinculo.ATIVO);
        verify(referenciaValidator).validarAtiva(TipoReferencia.CARGO, "c2");
        verify(referenciaValidator).validarAtiva(TipoReferencia.DEPARTAMENTO, "d2");
        verify(persistence).existeMatricula(EMP, "M2", ID);
        verify(persistence).existeVinculoAtivo(TRAB, EMP, ID);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Evento<?>> evento = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo(TipoEventoVinculo.VINCULO_ATUALIZADO);
    }

    @Test
    void matriculaDuplicadaDeveLancar422() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        when(persistence.existeMatricula(EMP, "M2", ID)).thenReturn(true);
        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao(null, null, "M2", null)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe um vínculo com a matrícula M2 nesta empresa");
        verify(persistence, never()).atualizar(any(), any());
    }

    @Test
    void reativarComOutroVinculoAtivoDeveLancar422() {
        when(persistence.buscarPorId(ID))
                .thenReturn(Optional.of(VinculoFixture.vinculoComStatus(StatusVinculo.AFASTADO)));
        when(persistence.existeVinculoAtivo(TRAB, EMP, ID)).thenReturn(true);
        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao(null, null, null, StatusVinculo.ATIVO)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O trabalhador já possui um vínculo ATIVO nesta empresa");
    }

    @Test
    void contratoInvalidoAposMesclarDeveLancar422() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        Vinculo experiencia = new Vinculo(null, null, null, null, null, TipoContrato.EXPERIENCIA,
                null, null, null, null, null);
        assertThatThrownBy(() -> useCase.atualizar(ID, experiencia))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim prevista é obrigatória para contrato EXPERIENCIA");
    }

    @Test
    void requisicoesInvalidasDevemSerRecusadas() {
        assertThatThrownBy(() -> useCase.atualizar(ID, null)).isInstanceOf(RequisicaoInvalidaException.class);
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.atualizar("x", VinculoFixture.alteracao()))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Vínculo não encontrado: x");
    }

    @Test
    void vinculoDesligadoOuPedidoDeDesligamentoDevemLancar422() {
        when(persistence.buscarPorId(ID))
                .thenReturn(Optional.of(VinculoFixture.vinculoComStatus(StatusVinculo.DESLIGADO)));
        assertThatThrownBy(() -> useCase.atualizar(ID, VinculoFixture.alteracao()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo desligado não pode ser alterado");

        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(VinculoFixture.vinculoSalvo()));
        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao(null, null, null, StatusVinculo.DESLIGADO)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessageContaining("/desligamento");
        verify(persistence, never()).atualizar(any(), any());
    }
}
