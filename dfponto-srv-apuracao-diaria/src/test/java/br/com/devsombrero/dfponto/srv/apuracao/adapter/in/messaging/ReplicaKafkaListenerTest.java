package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.replica.SincronizarReplicasInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.DiaJornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReplicaKafkaListenerTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 5);
    private static final LocalDate FIM = LocalDate.of(2026, 1, 9);

    @Mock private SincronizarReplicasInputPort sincronizar;
    @Mock private LoggerOutputPort logger;

    private ReplicaKafkaListener listener() {
        return new ReplicaKafkaListener(sincronizar, JsonMapper.builder().build(), logger);
    }

    static String evento(String tipo, String id, String dados) {
        return "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id + "\",\"dados\":" + dados + "}";
    }

    @Test
    void mensagensInvalidasDevemSerIgnoradas() {
        listener().consumirVinculo("nao-json");
        listener().consumirEscala("{\"tipo\":\"ESCALA_CRIADA\",\"dados\":{}}");

        verify(logger).error(eq(ReplicaKafkaListener.class), eq("Evento de vínculo ignorado: JSON inválido"), any());
        verify(logger).warn(ReplicaKafkaListener.class, "Evento de escala ignorado: sem id");
        verifyNoInteractions(sincronizar);
    }

    @Test
    void eventosDeVinculoDevemAtualizarReplica() {
        listener().consumirVinculo(evento("VINCULO_CRIADO", "v", "{\"dataAdmissao\":\"2026-01-05\"}"));
        listener().consumirVinculo(evento("VINCULO_DESLIGADO", "v",
                "{\"dataAdmissao\":\"2026-01-05\",\"dataDemissao\":\"2026-01-09\"}"));
        listener().consumirVinculo(evento("VINCULO_REMOVIDO", "v", "{}"));
        listener().consumirVinculo(evento("OUTRO", "v", "{}"));
        listener().consumirVinculo(evento("VINCULO_ATUALIZADO", "v", "{\"dataAdmissao\":\"ontem\"}"));

        verify(sincronizar).atualizarVinculo(new VinculoReplica("v", INICIO, null));
        verify(sincronizar).atualizarVinculo(new VinculoReplica("v", INICIO, FIM));
        verify(sincronizar).removerVinculo("v");
        verify(logger).info(ReplicaKafkaListener.class, "Evento OUTRO ignorado");
        verify(logger).error(eq(ReplicaKafkaListener.class), eq("Evento de vínculo ignorado: dados inválidos"),
                any(DateTimeException.class));
    }

    @Test
    void eventosDeJornadaDevemAtualizarReplica() {
        String dias = "{\"toleranciaMinutos\":5,\"dias\":[{\"diaSemana\":\"MONDAY\",\"folga\":false,"
                + "\"entrada\":\"08:00\",\"saidaIntervalo\":\"12:00\",\"retornoIntervalo\":\"13:00\","
                + "\"saida\":\"17:00\"},{\"diaSemana\":\"SUNDAY\",\"folga\":true}]}";
        listener().consumirJornada(evento("JORNADA_CRIADA", "j", dias));
        listener().consumirJornada(evento("JORNADA_ATUALIZADA", "j", "{}"));
        listener().consumirJornada(evento("JORNADA_REMOVIDA", "j", "{}"));
        listener().consumirJornada(evento("OUTRO", "j", "{}"));
        listener().consumirJornada(evento("JORNADA_CRIADA", "j", "{\"dias\":[{\"diaSemana\":\"FERIADO\"}]}"));

        verify(sincronizar).atualizarJornada(new JornadaReplica("j", 5, List.of(
                new DiaJornadaReplica(DayOfWeek.MONDAY, false, LocalTime.of(8, 0), LocalTime.of(12, 0),
                        LocalTime.of(13, 0), LocalTime.of(17, 0)),
                new DiaJornadaReplica(DayOfWeek.SUNDAY, true, null, null, null, null))));
        verify(sincronizar).atualizarJornada(new JornadaReplica("j", 0, List.of()));
        verify(sincronizar).removerJornada("j");
        verify(logger).error(eq(ReplicaKafkaListener.class), eq("Evento de jornada ignorado: dados inválidos"),
                any(IllegalArgumentException.class));
    }
}
