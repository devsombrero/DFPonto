package br.com.devsombrero.dfponto.srv.marcacao.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.vinculo.SincronizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
public class VinculoKafkaListener {

    private final SincronizarVinculoInputPort sincronizarVinculoInputPort;
    private final JsonMapper jsonMapper;
    private final LoggerOutputPort logger;

    public VinculoKafkaListener(
            final SincronizarVinculoInputPort sincronizarVinculoInputPort,
            final JsonMapper jsonMapper,
            final LoggerOutputPort logger
    ) {
        this.sincronizarVinculoInputPort = sincronizarVinculoInputPort;
        this.jsonMapper = jsonMapper;
        this.logger = logger;
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.vinculo}")
    public void consumirVinculo(String mensagem) {
        JsonNode evento;
        try {
            evento = jsonMapper.readTree(mensagem);
        } catch (JacksonException erro) {
            logger.error(getClass(), "Evento de vínculo ignorado: JSON inválido", erro);
            return;
        }
        String tipoEvento = evento.path("tipo").asString("");
        String id = evento.path("id").asString("");
        if (id.isBlank()) {
            logger.warn(getClass(), "Evento de vínculo ignorado: sem id");
            return;
        }
        if (tipoEvento.endsWith("_REMOVIDO")) {
            sincronizarVinculoInputPort.remover(id);
            return;
        }
        if (tipoEvento.endsWith("_CRIADO") || tipoEvento.endsWith("_ATUALIZADO")
                || tipoEvento.endsWith("_DESLIGADO")) {
            JsonNode dados = evento.path("dados");
            LocalDate dataAdmissao;
            try {
                dataAdmissao = data(dados.path("dataAdmissao").asString(null));
            } catch (DateTimeParseException erro) {
                logger.error(getClass(), "Evento de vínculo ignorado: data de admissão inválida", erro);
                return;
            }
            sincronizarVinculoInputPort.atualizar(new VinculoReplica(
                    id,
                    dados.path("matricula").asString(null),
                    dataAdmissao,
                    "ATIVO".equals(dados.path("status").asString(""))
            ));
            return;
        }
        logger.info(getClass(), "Evento " + tipoEvento + " ignorado");
    }

    private static LocalDate data(String valor) {
        return valor == null ? null : LocalDate.parse(valor);
    }
}
