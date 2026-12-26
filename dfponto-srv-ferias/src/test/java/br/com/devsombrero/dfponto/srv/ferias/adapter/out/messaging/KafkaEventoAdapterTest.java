package br.com.devsombrero.dfponto.srv.ferias.adapter.out.messaging;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.ferias.domain.event.TipoEventoFerias;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaEventoAdapterTest {

    private static final String TOPICO = "ferias.eventos";

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;
    @Mock
    private LoggerOutputPort logger;

    private KafkaEventoAdapter adapter;

    private final Evento<?> evento = Evento.de(
            TipoEventoFerias.FERIAS_PROGRAMADAS, FeriasFixture.ID, FeriasFixture.retornoFerias()
    );

    @BeforeEach
    void setUp() {
        adapter = new KafkaEventoAdapter(kafkaTemplate, JsonMapper.builder().build(), logger, TOPICO);
    }

    @Test
    void devePublicarEnvelopeJsonComChaveDoAgregado() {
        when(kafkaTemplate.send(eq(TOPICO), eq(FeriasFixture.ID), anyString()))
                .thenReturn(CompletableFuture.completedFuture(new SendResult<>(null, null)));

        adapter.publicar(evento);

        ArgumentCaptor<String> mensagem = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq(TOPICO), eq(FeriasFixture.ID), mensagem.capture());
        assertThat(mensagem.getValue())
                .contains("\"tipo\":\"FERIAS_PROGRAMADAS\"")
                .contains("\"id\":\"" + FeriasFixture.ID + "\"")
                .contains("\"ocorridoEm\"")
                .contains("\"vinculoId\":\"" + FeriasFixture.VINCULO_ID + "\"");
        verify(logger).info(KafkaEventoAdapter.class,
                "Evento FERIAS_PROGRAMADAS publicado no tópico " + TOPICO);
    }

    @Test
    void deveRegistrarErroQuandoPublicacaoFalha() {
        RuntimeException erro = new RuntimeException("broker indisponível");
        when(kafkaTemplate.send(eq(TOPICO), eq(FeriasFixture.ID), anyString()))
                .thenReturn(CompletableFuture.failedFuture(erro));

        adapter.publicar(evento);

        verify(logger).error(KafkaEventoAdapter.class,
                "Falha ao publicar evento FERIAS_PROGRAMADAS no tópico " + TOPICO, erro);
    }

    @Test
    void deveRegistrarErroQuandoEnvioFalhaAntesDoFuture() {
        RuntimeException erro = new RuntimeException("metadados indisponíveis");
        when(kafkaTemplate.send(eq(TOPICO), eq(FeriasFixture.ID), anyString())).thenThrow(erro);

        adapter.publicar(evento);

        verify(logger).error(KafkaEventoAdapter.class,
                "Falha ao publicar evento FERIAS_PROGRAMADAS no tópico " + TOPICO, erro);
    }
}
