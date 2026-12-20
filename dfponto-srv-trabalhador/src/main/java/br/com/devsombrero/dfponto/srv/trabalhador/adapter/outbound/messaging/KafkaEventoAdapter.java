package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.messaging;

import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class KafkaEventoAdapter implements EventoOutputPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final LoggerOutputPort logger;
    private final String topico;

    public KafkaEventoAdapter(
            final KafkaTemplate<String, String> kafkaTemplate,
            final JsonMapper jsonMapper,
            final LoggerOutputPort logger,
            @Value("${dfponto.kafka.topico}") final String topico
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.logger = logger;
        this.topico = topico;
    }

    @Override
    public void publicar(Evento<?> evento) {
        try {
            enviar(evento);
        } catch (RuntimeException erro) {
            logger.error(getClass(), "Falha ao publicar evento " + evento.tipo()
                    + " no tópico " + topico, erro);
        }
    }

    private void enviar(Evento<?> evento) {
        String mensagem = jsonMapper.writeValueAsString(evento);

        kafkaTemplate.send(topico, evento.id(), mensagem)
                .whenComplete((resultado, erro) -> {
                    if (erro != null) {
                        logger.error(getClass(), "Falha ao publicar evento " + evento.tipo()
                                + " no tópico " + topico, erro);
                        return;
                    }

                    logger.info(getClass(), "Evento " + evento.tipo()
                            + " publicado no tópico " + topico);
                });
    }
}
