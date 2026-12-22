package br.com.devsombrero.dfponto.srv.apuracao.application.usecase;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.CalcularApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao.ApuracaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.usecase.apuracao.BuscarApuracaoUseCase;
import br.com.devsombrero.dfponto.srv.apuracao.application.usecase.apuracao.ReprocessarApuracaoUseCase;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.HOJE;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutrosApuracaoUseCasesTest {

    private static final LocalDate INICIO_PADRAO = LocalDate.of(1900, 1, 1);
    private static final LocalDate FIM_PADRAO = LocalDate.of(3000, 1, 1);

    @Mock private ApuracaoPersistenceOutputPort persistence;
    @Mock private ReplicaPersistenceOutputPort replicas;
    @Mock private CalcularApuracaoInputPort calcular;
    @Mock private LoggerOutputPort logger;

    private BuscarApuracaoUseCase buscar() {
        return new BuscarApuracaoUseCase(persistence, logger);
    }

    private ReprocessarApuracaoUseCase reprocessar() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(ApuracaoFixture.AGORA.atZone(zona).toInstant(), zona);
        return new ReprocessarApuracaoUseCase(calcular, replicas, clock, logger);
    }

    @Test
    void buscarPorIdEPorDataDevemConverterOuFalhar() {
        when(persistence.buscarPorId(ApuracaoFixture.ID)).thenReturn(Optional.of(ApuracaoFixture.apuracao()));
        when(persistence.buscarPorId("x")).thenReturn(Optional.empty());
        when(persistence.buscarPorVinculoEData(VINCULO_ID, DATA)).thenReturn(Optional.of(ApuracaoFixture.apuracao()));
        when(persistence.buscarPorVinculoEData(VINCULO_ID, HOJE)).thenReturn(Optional.empty());

        assertThat(buscar().buscarPorId(ApuracaoFixture.ID)).isEqualTo(ApuracaoFixture.retornoApuracao());
        assertThat(buscar().buscarPorData(VINCULO_ID, DATA)).isEqualTo(ApuracaoFixture.retornoApuracao());
        assertThatThrownBy(() -> buscar().buscarPorId("x"))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Apuração não encontrada: x");
        assertThatThrownBy(() -> buscar().buscarPorData(VINCULO_ID, HOJE))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Apuração não encontrada para o vínculo " + VINCULO_ID + " em " + HOJE);
    }

    @Test
    void buscarPorVinculoDeveAplicarPeriodoPadrao() {
        Paginado<?> vazio = new Paginado<>(List.of(ApuracaoFixture.apuracao()), 0, 10, 1, 1L);
        when(persistence.buscarPorPeriodo(VINCULO_ID, INICIO_PADRAO, FIM_PADRAO, 10, 0)).thenAnswer(inv -> vazio);
        when(persistence.buscarPorPeriodo(VINCULO_ID, DATA, HOJE, 5, 1)).thenAnswer(inv -> vazio);
        when(persistence.buscarPorPeriodo(VINCULO_ID, DATA, FIM_PADRAO, 5, 1)).thenAnswer(inv -> vazio);

        assertThat(buscar().buscarPorVinculo(VINCULO_ID, null, null, 10, 0).conteudo())
                .containsExactly(ApuracaoFixture.retornoApuracao());
        assertThat(buscar().buscarPorVinculo(VINCULO_ID, DATA, HOJE, 5, 1).totalElementos()).isEqualTo(1L);
        assertThat(buscar().buscarPorVinculo(VINCULO_ID, DATA, null, 5, 1).conteudo()).hasSize(1);
    }

    @Test
    void buscarPorVinculoDeveValidarParametros() {
        assertThatThrownBy(() -> buscar().buscarPorVinculo(VINCULO_ID, null, null, 0, 0))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Parâmetros de paginação inválidos");
        assertThatThrownBy(() -> buscar().buscarPorVinculo(VINCULO_ID, null, null, 10, -1))
                .isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> buscar().buscarPorVinculo(VINCULO_ID, HOJE, DATA, 10, 0))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");
        verifyNoInteractions(persistence);
    }

    @Test
    void reprocessarDeveDelegarParaOCalculo() {
        when(replicas.buscarVinculo(VINCULO_ID)).thenReturn(Optional.of(ApuracaoFixture.vinculo()));
        when(calcular.calcularPeriodo(VINCULO_ID, DATA, HOJE)).thenReturn(List.of(ApuracaoFixture.retornoApuracao()));

        assertThat(reprocessar().reprocessar(VINCULO_ID, DATA, HOJE)).containsExactly(ApuracaoFixture.retornoApuracao());
    }

    @Test
    void reprocessarDeveValidarPeriodoEVinculo() {
        when(replicas.buscarVinculo("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reprocessar().reprocessar(null, DATA, HOJE))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Vínculo e período são obrigatórios");
        assertThatThrownBy(() -> reprocessar().reprocessar(VINCULO_ID, null, HOJE))
                .isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> reprocessar().reprocessar(VINCULO_ID, DATA, null))
                .isInstanceOf(RequisicaoInvalidaException.class);
        assertThatThrownBy(() -> reprocessar().reprocessar(VINCULO_ID, HOJE, DATA))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Data de fim não pode ser anterior à data de início");
        assertThatThrownBy(() -> reprocessar().reprocessar(VINCULO_ID, HOJE.minusDays(62), HOJE))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O período de reprocessamento deve ter no máximo 62 dias");
        assertThatThrownBy(() -> reprocessar().reprocessar(VINCULO_ID, HOJE, HOJE.plusDays(1)))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Não é possível reprocessar datas futuras");
        assertThatThrownBy(() -> reprocessar().reprocessar("x", HOJE.minusDays(61), HOJE))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Vínculo não encontrado: x");
        verifyNoInteractions(calcular);
    }
}
