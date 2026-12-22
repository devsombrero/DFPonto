package br.com.devsombrero.dfponto.srv.marcacao.application.usecase;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao.MarcacaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao.BuscarMarcacaoUseCase;
import br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao.DesconsiderarMarcacaoUseCase;
import br.com.devsombrero.dfponto.srv.marcacao.application.usecase.vinculo.SincronizarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.TipoEventoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutrosMarcacaoUseCasesTest {

    private static final String ID = MarcacaoFixture.ID;
    private static final String VINCULO = MarcacaoFixture.VINCULO_ID;
    private static final LocalDate DIA = LocalDate.of(2026, 1, 10);

    @Mock private MarcacaoPersistenceOutputPort persistence;
    @Mock private VinculoReplicaOutputPort vinculos;
    @Mock private EventoOutputPort evento;
    @Mock private LoggerOutputPort logger;

    private BuscarMarcacaoUseCase buscar() {
        return new BuscarMarcacaoUseCase(persistence, logger);
    }

    private void periodo(LocalDateTime inicio, LocalDateTime fim) {
        when(persistence.buscarPorPeriodo(VINCULO, inicio, fim, 10, 0))
                .thenReturn(new Paginado<>(List.of(MarcacaoFixture.marcacaoSalva()), 0, 10, 1, 1L));
    }

    @Test
    void buscarPorIdDeveRetornarOuLancar404() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(MarcacaoFixture.marcacaoSalva()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());

        assertThat(buscar().buscarPorId(ID).nsr()).isEqualTo(1L);
        assertThatThrownBy(() -> buscar().buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Marcação não encontrada: x");
    }

    @Test
    void buscarPorVinculoDeveConverterPeriodoEmDataHora() {
        LocalDateTime inicioPadrao = LocalDate.of(1900, 1, 1).atStartOfDay();
        LocalDateTime fimPadrao = LocalDate.of(3000, 1, 1).atStartOfDay();
        periodo(DIA.atStartOfDay(), DIA.plusDays(1).atStartOfDay());
        periodo(inicioPadrao, fimPadrao);
        periodo(DIA.atStartOfDay(), fimPadrao);
        periodo(inicioPadrao, DIA.plusDays(1).atStartOfDay());

        assertThat(buscar().buscarPorVinculo(VINCULO, DIA, DIA, 10, 0).conteudo()).hasSize(1);
        assertThat(buscar().buscarPorVinculo(VINCULO, null, null, 10, 0).totalElementos()).isEqualTo(1L);
        assertThat(buscar().buscarPorVinculo(VINCULO, DIA, null, 10, 0).conteudo()).hasSize(1);
        assertThat(buscar().buscarPorVinculo(VINCULO, null, DIA, 10, 0).conteudo().getFirst().id()).isEqualTo(ID);
    }

    @Test
    void buscarPorVinculoComParametrosInvalidosDeveLancar400() {
        assertThatThrownBy(() -> buscar().buscarPorVinculo(VINCULO, null, null, 0, 0))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Parâmetros de paginação inválidos");
        assertThatThrownBy(() -> buscar().buscarPorVinculo(VINCULO, null, null, 10, -1))
                .isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> buscar().buscarPorVinculo(VINCULO, DIA, DIA.minusDays(1), 10, 0))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");
        verifyNoInteractions(persistence);
    }

    @Test
    void desconsiderarDeveSalvarStatusEPublicar() {
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(MarcacaoFixture.marcacaoSalva()));
        when(persistence.desconsiderar(eq(ID), any())).thenAnswer(inv -> inv.getArgument(1));

        assertThat(new DesconsiderarMarcacaoUseCase(persistence, evento, logger).desconsiderar(ID, "Duplicada").status())
                .isEqualTo(StatusMarcacao.DESCONSIDERADA);

        ArgumentCaptor<Evento<?>> publicado = ArgumentCaptor.forClass(Evento.class);
        verify(evento).publicar(publicado.capture());
        assertThat(publicado.getValue().tipo()).isEqualTo(TipoEventoMarcacao.MARCACAO_DESCONSIDERADA);
    }

    @Test
    void desconsiderarInexistenteOuJaDesconsideradaDeveFalhar() {
        Marcacao desconsiderada = MarcacaoFixture.marcacaoSalva().desconsiderada("Duplicada");
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(desconsiderada));
        DesconsiderarMarcacaoUseCase useCase = new DesconsiderarMarcacaoUseCase(persistence, evento, logger);

        assertThatThrownBy(() -> useCase.desconsiderar("x", "Motivo"))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Marcação não encontrada: x");
        assertThatThrownBy(() -> useCase.desconsiderar(ID, "Motivo"))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage("A marcação já foi desconsiderada");
        verifyNoInteractions(evento);
    }

    @Test
    void sincronizarVinculoDeveSalvarERemoverReplica() {
        SincronizarVinculoUseCase useCase = new SincronizarVinculoUseCase(vinculos, logger);

        useCase.atualizar(MarcacaoFixture.vinculoAtivo());
        useCase.remover(VINCULO);

        verify(vinculos).salvar(MarcacaoFixture.vinculoAtivo());
        verify(vinculos).remover(VINCULO);
    }
}
