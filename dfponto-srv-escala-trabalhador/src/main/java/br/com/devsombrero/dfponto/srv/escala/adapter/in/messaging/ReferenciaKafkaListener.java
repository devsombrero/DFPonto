package br.com.devsombrero.dfponto.srv.escala.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.escala.application.port.in.referencia.SincronizarReferenciaInputPort;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Referencia;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;

@Component
public class ReferenciaKafkaListener {

    private static final Set<String> STATUS_ATIVOS = Set.of("ATIVO", "ATIVA");

    private final SincronizarReferenciaInputPort sincronizarReferenciaInputPort;
    private final JsonMapper jsonMapper;
    private final LoggerOutputPort logger;

    public ReferenciaKafkaListener(
            final SincronizarReferenciaInputPort sincronizarReferenciaInputPort,
            final JsonMapper jsonMapper,
            final LoggerOutputPort logger
    ) {
        this.sincronizarReferenciaInputPort = sincronizarReferenciaInputPort;
        this.jsonMapper = jsonMapper;
        this.logger = logger;
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.vinculo}")
    public void consumirVinculo(String mensagem) {
        processar(TipoReferencia.VINCULO, "matricula", mensagem);
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.jornada}")
    public void consumirJornada(String mensagem) {
        processar(TipoReferencia.JORNADA, "descricao", mensagem);
    }

    private void processar(TipoReferencia tipo, String campoNome, String mensagem) {
        JsonNode evento;
        try {
            evento = jsonMapper.readTree(mensagem);
        } catch (JacksonException erro) {
            logger.error(getClass(), "Evento de " + tipo + " ignorado: JSON inválido", erro);
            return;
        }
        String tipoEvento = evento.path("tipo").asString("");
        String id = evento.path("id").asString("");
        if (id.isBlank()) {
            logger.warn(getClass(), "Evento de " + tipo + " ignorado: sem id");
            return;
        }
        if (tipoEvento.endsWith("_REMOVIDO") || tipoEvento.endsWith("_REMOVIDA")) {
            sincronizarReferenciaInputPort.remover(tipo, id);
            return;
        }
        if (tipoEvento.contains("_CRIAD") || tipoEvento.contains("_ATUALIZAD")
                || tipoEvento.contains("_DESLIGAD")) {
            JsonNode dados = evento.path("dados");
            sincronizarReferenciaInputPort.atualizar(new Referencia(
                    tipo,
                    id,
                    dados.path(campoNome).asString(null),
                    !dados.has("status") || STATUS_ATIVOS.contains(dados.path("status").asString(""))
            ));
            return;
        }
        logger.info(getClass(), "Evento " + tipoEvento + " ignorado");
    }
}
