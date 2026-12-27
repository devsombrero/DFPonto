package br.com.devsombrero.dfponto.srv.afastamento.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.afastamento.application.port.in.referencia.SincronizarReferenciaInputPort;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReferenciaKafkaListenerTest {

    @Mock private SincronizarReferenciaInputPort port;
    @Mock private LoggerOutputPort logger;

    private ReferenciaKafkaListener listener() {
        return new ReferenciaKafkaListener(port, JsonMapper.builder().build(), logger);
    }

    private static String evento(String tipo, String id, String dados) {
        return "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id + "\",\"ocorridoEm\":\"2026-01-10T08:30:00\",\"dados\":" + dados + "}";
    }

    @Test
    void vinculoCriadoAtivoEDesligadoDevemAtualizarReplica() {
        listener().consumirVinculo(evento("VINCULO_CRIADO", "v1", "{\"matricula\":\"M1\",\"status\":\"ATIVO\"}"));
        listener().consumirVinculo(evento("VINCULO_DESLIGADO", "v2", "{\"matricula\":\"M2\",\"status\":\"DESLIGADO\"}"));
        verify(port).atualizar(new Referencia(TipoReferencia.VINCULO, "v1", "M1", true));
        verify(port).atualizar(new Referencia(TipoReferencia.VINCULO, "v2", "M2", false));
    }

    @Test
    void vinculoAtualizadoSemStatusDeveFicarAtivo() {
        listener().consumirVinculo(evento("VINCULO_ATUALIZADO", "v3", "{\"matricula\":\"M3\"}"));
        verify(port).atualizar(new Referencia(TipoReferencia.VINCULO, "v3", "M3", true));
    }

    @Test
    void remocaoDeveApagarReplica() {
        listener().consumirVinculo(evento("VINCULO_REMOVIDO", "v1", "{}"));
        verify(port).remover(TipoReferencia.VINCULO, "v1");
    }

    @Test
    void eventosDesconhecidosSemIdOuInvalidosDevemSerIgnorados() {
        listener().consumirVinculo(evento("CONTRATO_ARQUIVADO", "v1", "{}"));
        listener().consumirVinculo("{\"tipo\":\"VINCULO_CRIADO\"}");
        listener().consumirVinculo("{invalido");
        verifyNoInteractions(port);
        verify(logger).error(eq(ReferenciaKafkaListener.class), any(), any(JacksonException.class));
    }
}
