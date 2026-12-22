package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.replica.SincronizarReplicasInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.com.devsombrero.dfponto.srv.apuracao.adapter.in.messaging.ReplicaKafkaListenerTest.evento;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReplicaKafkaListenerEventosTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 5);
    private static final LocalDate FIM = LocalDate.of(2026, 1, 9);

    @Mock private SincronizarReplicasInputPort sincronizar;
    @Mock private LoggerOutputPort logger;

    private ReplicaKafkaListener listener() {
        return new ReplicaKafkaListener(sincronizar, JsonMapper.builder().build(), logger);
    }

    @Test
    void eventosDeEscalaDevemAtualizarReplica() {
        listener().consumirEscala(evento("ESCALA_CRIADA", "e",
                "{\"vinculoId\":\"v\",\"jornadaId\":\"j\",\"dataInicio\":\"2026-01-05\"}"));
        listener().consumirEscala(evento("ESCALA_ATUALIZADA", "e", "{\"vinculoId\":\"v\",\"jornadaId\":\"j\","
                + "\"dataInicio\":\"2026-01-05\",\"dataFim\":\"2026-01-09\"}"));
        listener().consumirEscala(evento("ESCALA_REMOVIDA", "e", "{}"));
        listener().consumirEscala(evento("OUTRO", "e", "{}"));
        listener().consumirEscala(evento("ESCALA_CRIADA", "e", "{\"jornadaId\":\"j\",\"dataInicio\":\"2026-01-05\"}"));
        listener().consumirEscala(evento("ESCALA_CRIADA", "e", "{\"vinculoId\":\"v\",\"jornadaId\":\"j\"}"));

        verify(sincronizar).atualizarEscala(new EscalaReplica("e", "v", "j", INICIO, null));
        verify(sincronizar).atualizarEscala(new EscalaReplica("e", "v", "j", INICIO, FIM));
        verify(sincronizar).removerEscala("e");
        verify(logger, times(2)).error(eq(ReplicaKafkaListener.class), eq("Evento de escala ignorado: dados inválidos"),
                any(IllegalArgumentException.class));
    }

    @Test
    void eventosDeMarcacaoDevemManterSomenteAsValidas() {
        MarcacaoReplica marcacao = new MarcacaoReplica("m", "v", LocalDateTime.of(2026, 1, 12, 8, 0));
        String valida = "{\"vinculoId\":\"v\",\"dataHora\":\"2026-01-12T08:00:00\",\"status\":\"VALIDA\"}";
        String desconsiderada = "{\"vinculoId\":\"v\",\"dataHora\":\"2026-01-12T08:00\",\"status\":\"DESCONSIDERADA\"}";
        listener().consumirMarcacao(evento("MARCACAO_REGISTRADA", "m", valida));
        listener().consumirMarcacao(evento("MARCACAO_REGISTRADA", "m", desconsiderada));
        listener().consumirMarcacao(evento("MARCACAO_DESCONSIDERADA", "m", desconsiderada));
        listener().consumirMarcacao(evento("OUTRO", "m", "{}"));

        verify(sincronizar).registrarMarcacao(marcacao);
        verify(sincronizar, times(2)).removerMarcacao(marcacao);
        verify(logger).info(ReplicaKafkaListener.class, "Evento OUTRO ignorado");
    }

    @Test
    void eventosDeAfastamentoEFeriasDevemAtualizarPeriodos() {
        listener().consumirAfastamento(evento("AFASTAMENTO_REGISTRADO", "a", "{\"vinculoId\":\"v\","
                + "\"dataInicio\":\"2026-01-05\",\"dataFim\":\"2026-01-09\",\"status\":\"ATIVO\"}"));
        listener().consumirAfastamento(evento("AFASTAMENTO_ATUALIZADO", "a", "{\"status\":\"CANCELADO\"}"));
        listener().consumirAfastamento(evento("AFASTAMENTO_CANCELADO", "a", "{}"));
        listener().consumirAfastamento(evento("OUTRO", "a", "{}"));
        listener().consumirAfastamento(evento("AFASTAMENTO_ATUALIZADO", "a", "{\"vinculoId\":\"v\",\"status\":\"ATIVO\"}"));
        listener().consumirFerias(evento("FERIAS_PROGRAMADAS", "f",
                "{\"vinculoId\":\"v\",\"dataInicio\":\"2026-01-05\",\"status\":\"PROGRAMADA\"}"));
        listener().consumirFerias(evento("FERIAS_ALTERADAS", "f", "{\"status\":\"CANCELADA\"}"));
        listener().consumirFerias(evento("FERIAS_CANCELADAS", "f", "{}"));

        verify(sincronizar).atualizarPeriodo(new PeriodoReplica("a", "v", TipoPeriodo.AFASTAMENTO, INICIO, FIM));
        verify(sincronizar, times(2)).removerPeriodo("a");
        verify(sincronizar).atualizarPeriodo(new PeriodoReplica("f", "v", TipoPeriodo.FERIAS, INICIO, null));
        verify(sincronizar, times(2)).removerPeriodo("f");
        verify(logger).info(ReplicaKafkaListener.class, "Evento OUTRO ignorado");
        verify(logger).error(eq(ReplicaKafkaListener.class), eq("Evento de afastamento ignorado: dados inválidos"),
                any(IllegalArgumentException.class));
    }
}
