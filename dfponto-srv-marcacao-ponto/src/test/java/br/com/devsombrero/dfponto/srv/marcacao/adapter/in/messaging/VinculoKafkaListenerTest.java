package br.com.devsombrero.dfponto.srv.marcacao.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.vinculo.SincronizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class VinculoKafkaListenerTest {

    @Mock private SincronizarVinculoInputPort sincronizar;
    @Mock private LoggerOutputPort logger;

    private VinculoKafkaListener listener() {
        return new VinculoKafkaListener(sincronizar, JsonMapper.builder().build(), logger);
    }

    private static String evento(String tipo, String id, String dados) {
        return "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id + "\",\"dados\":" + dados + "}";
    }

    @Test
    void criadoOuAtualizadoDeveAtualizarReplica() {
        listener().consumirVinculo(evento("VINCULO_CRIADO", "v1",
                "{\"matricula\":\"M1\",\"dataAdmissao\":\"2026-01-05\",\"status\":\"ATIVO\"}"));
        listener().consumirVinculo(evento("VINCULO_ATUALIZADO", "v2", "{\"status\":\"AFASTADO\"}"));

        verify(sincronizar).atualizar(new VinculoReplica("v1", "M1", LocalDate.of(2026, 1, 5), true));
        verify(sincronizar).atualizar(new VinculoReplica("v2", null, null, false));
    }

    @Test
    void desligadoDeveInativarERemovidoDeveApagar() {
        listener().consumirVinculo(evento("VINCULO_DESLIGADO", "v1",
                "{\"matricula\":\"M1\",\"dataAdmissao\":\"2026-01-05\",\"status\":\"DESLIGADO\"}"));
        listener().consumirVinculo(evento("VINCULO_REMOVIDO", "v1", "{}"));

        verify(sincronizar).atualizar(new VinculoReplica("v1", "M1", LocalDate.of(2026, 1, 5), false));
        verify(sincronizar).remover("v1");
    }

    @Test
    void mensagensInvalidasDevemSerIgnoradas() {
        listener().consumirVinculo("nao e json");
        listener().consumirVinculo(evento("VINCULO_CRIADO", "", "{}"));
        listener().consumirVinculo(evento("VINCULO_CRIADO", "v1", "{\"dataAdmissao\":\"05/01/2026\"}"));
        listener().consumirVinculo(evento("OUTRO_EVENTO", "v1", "{}"));

        verifyNoInteractions(sincronizar);
        verify(logger).error(eq(VinculoKafkaListener.class), eq("Evento de vínculo ignorado: JSON inválido"), any());
        verify(logger).warn(VinculoKafkaListener.class, "Evento de vínculo ignorado: sem id");
        verify(logger).error(eq(VinculoKafkaListener.class), anyString(), any(DateTimeParseException.class));
        verify(logger).info(VinculoKafkaListener.class, "Evento OUTRO_EVENTO ignorado");
    }
}
