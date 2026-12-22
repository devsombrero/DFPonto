package br.com.devsombrero.dfponto.srv.marcacao.application.usecase;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao.MarcacaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao.RegistrarMarcacaoUseCase;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.OrigemMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.TipoEventoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarMarcacaoUseCaseTest {

    private static final String VINCULO = MarcacaoFixture.VINCULO_ID;

    @Mock private MarcacaoPersistenceOutputPort persistence;
    @Mock private VinculoReplicaOutputPort vinculos;
    @Mock private EventoOutputPort evento;
    @Mock private LoggerOutputPort logger;

    private RegistrarMarcacaoUseCase useCase() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(MarcacaoFixture.AGORA.atZone(zona).toInstant(), zona);
        return new RegistrarMarcacaoUseCase(persistence, vinculos, evento, clock, logger);
    }

    private static Marcacao marcacao(LocalDateTime dataHora) {
        return new Marcacao(VINCULO, dataHora, OrigemMarcacao.REP, null);
    }

    @Test
    void registrarDeveGerarNsrSalvarEPublicar() {
        when(vinculos.buscar(VINCULO)).thenReturn(Optional.of(MarcacaoFixture.vinculoAtivo()));
        when(persistence.existeValidaNoMinuto(VINCULO, MarcacaoFixture.DATA_HORA)).thenReturn(false);
        when(persistence.ultimoNsr(VINCULO)).thenReturn(4L);
        when(persistence.salvar(any())).thenReturn(MarcacaoFixture.marcacaoSalva());

        assertThat(useCase().registrar(marcacao(MarcacaoFixture.DATA_HORA.plusSeconds(45))).id())
                .isEqualTo(MarcacaoFixture.ID);

        ArgumentCaptor<Marcacao> salva = ArgumentCaptor.forClass(Marcacao.class);
        verify(persistence).salvar(salva.capture());
        assertThat(salva.getValue().nsr()).isEqualTo(5L);
        assertThat(salva.getValue().status()).isEqualTo(StatusMarcacao.VALIDA);
        assertThat(salva.getValue().dataHora()).isEqualTo(MarcacaoFixture.DATA_HORA);
        ArgumentCaptor<Evento<?>> publicado = ArgumentCaptor.forClass(Evento.class);
        verify(evento).publicar(publicado.capture());
        assertThat(publicado.getValue().tipo()).isEqualTo(TipoEventoMarcacao.MARCACAO_REGISTRADA);
        assertThat(publicado.getValue().id()).isEqualTo(MarcacaoFixture.ID);
    }

    @Test
    void requisicaoNulaOuFuturaDeveSerRecusada() {
        assertThatThrownBy(() -> useCase().registrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Marcação não pode ser nula");
        assertThatThrownBy(() -> useCase().registrar(marcacao(MarcacaoFixture.AGORA.plusMinutes(5))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A marcação não pode estar no futuro");
        assertThatThrownBy(() -> useCase().registrar(marcacao(MarcacaoFixture.AGORA.withSecond(0).plusSeconds(61))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A marcação não pode estar no futuro");
        verifyNoInteractions(vinculos, persistence, evento);
    }

    @Test
    void vinculoInexistenteOuInativoDeveLancar422() {
        String mensagem = "Vínculo não encontrado ou inativo: " + VINCULO;
        when(vinculos.buscar(VINCULO)).thenReturn(Optional.empty())
                .thenReturn(Optional.of(new VinculoReplica(VINCULO, "M1", MarcacaoFixture.ADMISSAO, false)));

        assertThatThrownBy(() -> useCase().registrar(MarcacaoFixture.marcacaoNova()))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> useCase().registrar(MarcacaoFixture.marcacaoNova()))
                .isInstanceOf(EntidadeUnprocessableException.class).hasMessage(mensagem);
        verifyNoInteractions(persistence, evento);
    }

    @Test
    void marcacaoAnteriorAAdmissaoDeveLancar422() {
        when(vinculos.buscar(VINCULO)).thenReturn(Optional.of(MarcacaoFixture.vinculoAtivo()));

        assertThatThrownBy(() -> useCase().registrar(marcacao(MarcacaoFixture.ADMISSAO.minusDays(1).atTime(8, 0))))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("A marcação não pode ser anterior à admissão do vínculo");
        verifyNoInteractions(persistence, evento);
    }

    @Test
    void vinculoSemAdmissaoNaoBloqueiaEMinutoDuplicadoDeveLancar422() {
        when(vinculos.buscar(VINCULO)).thenReturn(Optional.of(new VinculoReplica(VINCULO, "M1", null, true)));
        when(persistence.existeValidaNoMinuto(VINCULO, MarcacaoFixture.DATA_HORA)).thenReturn(true);

        assertThatThrownBy(() -> useCase().registrar(MarcacaoFixture.marcacaoNova()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage(RegistrarMarcacaoUseCase.MENSAGEM_MINUTO_DUPLICADO);
        verify(persistence, never()).salvar(any());
        verifyNoInteractions(evento);
    }
}
