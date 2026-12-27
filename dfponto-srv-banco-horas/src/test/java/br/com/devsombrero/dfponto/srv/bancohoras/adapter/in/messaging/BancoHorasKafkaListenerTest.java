package br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica.SincronizarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica.SincronizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.DateTimeException;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.APURACAO_ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class BancoHorasKafkaListenerTest {

    @Mock private SincronizarVinculoInputPort vinculos;
    @Mock private SincronizarApuracaoInputPort apuracoes;
    @Mock private LoggerOutputPort logger;

    private BancoHorasKafkaListener listener() {
        return new BancoHorasKafkaListener(vinculos, apuracoes, JsonMapper.builder().build(), logger);
    }

    private static String evento(String tipo, String id, String dados) {
        return "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id + "\",\"dados\":" + dados + "}";
    }

    @Test
    void mensagensInvalidasDevemSerIgnoradas() {
        listener().consumirVinculo("nao-json");
        listener().consumirApuracao("{\"tipo\":\"APURACAO_CALCULADA\",\"dados\":{}}");

        verify(logger).error(eq(BancoHorasKafkaListener.class), eq("Evento de vínculo ignorado: JSON inválido"), any());
        verify(logger).warn(BancoHorasKafkaListener.class, "Evento de apuração ignorado: sem id");
        verifyNoInteractions(vinculos, apuracoes);
    }

    @Test
    void eventosDeVinculoDevemAtualizarReplica() {
        listener().consumirVinculo(evento("VINCULO_CRIADO", VINCULO_ID, "{\"status\":\"ATIVO\"}"));
        listener().consumirVinculo(evento("VINCULO_DESLIGADO", "v2", "{\"status\":\"DESLIGADO\"}"));
        listener().consumirVinculo(evento("VINCULO_REMOVIDO", VINCULO_ID, "{}"));
        listener().consumirVinculo(evento("OUTRO", VINCULO_ID, "{}"));

        verify(vinculos).atualizar(new VinculoReplica(VINCULO_ID, true));
        verify(vinculos).atualizar(new VinculoReplica("v2", false));
        verify(vinculos).remover(VINCULO_ID);
        verify(logger).info(BancoHorasKafkaListener.class, "Evento OUTRO ignorado");
    }

    @Test
    void eventosDeApuracaoDevemSincronizarLancamentos() {
        String dados = "{\"vinculoId\":\"vinculo-1\",\"data\":\"2026-01-12\",\"saldoMinutos\":-15}";
        listener().consumirApuracao(evento("APURACAO_CALCULADA", APURACAO_ID, dados));
        listener().consumirApuracao(evento("APURACAO_REMOVIDA", APURACAO_ID, dados));
        listener().consumirApuracao(evento("OUTRO", APURACAO_ID, dados));
        listener().consumirApuracao(evento("APURACAO_CALCULADA", APURACAO_ID, "{\"data\":\"2026-01-12\"}"));
        listener().consumirApuracao(evento("APURACAO_CALCULADA", APURACAO_ID, "{\"vinculoId\":\"v\",\"data\":\"ontem\"}"));

        verify(apuracoes).sincronizar(APURACAO_ID, VINCULO_ID, DATA, -15);
        verify(apuracoes).sincronizar(APURACAO_ID, VINCULO_ID, DATA, 0);
        verify(logger).info(BancoHorasKafkaListener.class, "Evento OUTRO ignorado");
        verify(logger).error(eq(BancoHorasKafkaListener.class), eq("Evento de apuração ignorado: dados inválidos"),
                any(IllegalArgumentException.class));
        verify(logger).error(eq(BancoHorasKafkaListener.class), eq("Evento de apuração ignorado: dados inválidos"),
                any(DateTimeException.class));
    }
}
