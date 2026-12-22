package br.com.devsombrero.dfponto.srv.escala.adapter.out.messaging;

import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.escala.domain.event.TipoEventoEscala;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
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

    private static final String TOPICO = "escala.eventos";

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;
    @Mock
    private LoggerOutputPort logger;

    private KafkaEventoAdapter adapter;

    private final Evento<?> evento = Evento.de(
            TipoEventoEscala.ESCALA_CRIADA, EscalaFixture.ID, EscalaFixture.retornoEscala()
    );

    @BeforeEach
    void setUp() {
        adapter = new KafkaEventoAdapter(kafkaTemplate, JsonMapper.builder().build(), logger, TOPICO);
    }

    @Test
    void devePublicarEnvelopeJsonComChaveDoAgregado() {
        when(kafkaTemplate.send(eq(TOPICO), eq(EscalaFixture.ID), anyString()))
                .thenReturn(CompletableFuture.completedFuture(new SendResult<>(null, null)));

        adapter.publicar(evento);

        ArgumentCaptor<String> mensagem = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq(TOPICO), eq(EscalaFixture.ID), mensagem.capture());
        assertThat(mensagem.getValue())
                .contains("\"tipo\":\"ESCALA_CRIADA\"")
                .contains("\"id\":\"" + EscalaFixture.ID + "\"")
                .contains("\"ocorridoEm\"")
                .contains("\"vinculoId\":\"" + EscalaFixture.VINCULO_ID + "\"");
        verify(logger).info(KafkaEventoAdapter.class,
                "Evento ESCALA_CRIADA publicado no tópico " + TOPICO);
    }

    @Test
    void deveRegistrarErroQuandoPublicacaoFalha() {
        RuntimeException erro = new RuntimeException("broker indisponível");
        when(kafkaTemplate.send(eq(TOPICO), eq(EscalaFixture.ID), anyString()))
                .thenReturn(CompletableFuture.failedFuture(erro));

        adapter.publicar(evento);

        verify(logger).error(KafkaEventoAdapter.class,
                "Falha ao publicar evento ESCALA_CRIADA no tópico " + TOPICO, erro);
    }

    @Test
    void deveRegistrarErroQuandoEnvioFalhaAntesDoFuture() {
        RuntimeException erro = new RuntimeException("metadados indisponíveis");
        when(kafkaTemplate.send(eq(TOPICO), eq(EscalaFixture.ID), anyString())).thenThrow(erro);

        adapter.publicar(evento);

        verify(logger).error(KafkaEventoAdapter.class,
                "Falha ao publicar evento ESCALA_CRIADA no tópico " + TOPICO, erro);
    }
}
