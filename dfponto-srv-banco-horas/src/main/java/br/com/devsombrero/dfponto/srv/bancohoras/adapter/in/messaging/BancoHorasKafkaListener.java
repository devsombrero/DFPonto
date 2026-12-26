package br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica.SincronizarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica.SincronizarVinculoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.DateTimeException;
import java.time.LocalDate;

@Component
public class BancoHorasKafkaListener {

    private final SincronizarVinculoInputPort sincronizarVinculo;
    private final SincronizarApuracaoInputPort sincronizarApuracao;
    private final JsonMapper jsonMapper;
    private final LoggerOutputPort logger;

    public BancoHorasKafkaListener(
            final SincronizarVinculoInputPort sincronizarVinculo,
            final SincronizarApuracaoInputPort sincronizarApuracao,
            final JsonMapper jsonMapper,
            final LoggerOutputPort logger
    ) {
        this.sincronizarVinculo = sincronizarVinculo;
        this.sincronizarApuracao = sincronizarApuracao;
        this.jsonMapper = jsonMapper;
        this.logger = logger;
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.vinculo}")
    public void consumirVinculo(String mensagem) {
        processar("vínculo", mensagem, (tipo, id, dados) -> {
            if (tipo.equals("VINCULO_REMOVIDO")) {
                sincronizarVinculo.remover(id);
            } else if (tipo.startsWith("VINCULO_")) {
                sincronizarVinculo.atualizar(new VinculoReplica(id, "ATIVO".equals(dados.path("status").asString(""))));
            } else {
                ignorar(tipo);
            }
        });
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.apuracao}")
    public void consumirApuracao(String mensagem) {
        processar("apuração", mensagem, (tipo, id, dados) -> {
            boolean removida = tipo.equals("APURACAO_REMOVIDA");
            if (!removida && !tipo.equals("APURACAO_CALCULADA")) {
                ignorar(tipo);
                return;
            }
            String vinculoId = dados.path("vinculoId").asString("");
            if (vinculoId.isBlank()) {
                throw new IllegalArgumentException("Campo obrigatório ausente: vinculoId");
            }
            LocalDate data = LocalDate.parse(dados.path("data").asString(""));
            sincronizarApuracao.sincronizar(id, vinculoId, data, removida ? 0 : dados.path("saldoMinutos").asInt(0));
        });
    }

    private void processar(String origem, String mensagem, Acao acao) {
        JsonNode evento;
        try {
            evento = jsonMapper.readTree(mensagem);
        } catch (JacksonException erro) {
            logger.error(getClass(), "Evento de " + origem + " ignorado: JSON inválido", erro);
            return;
        }
        String id = evento.path("id").asString("");
        if (id.isBlank()) {
            logger.warn(getClass(), "Evento de " + origem + " ignorado: sem id");
            return;
        }
        try {
            acao.executar(evento.path("tipo").asString(""), id, evento.path("dados"));
        } catch (DateTimeException | IllegalArgumentException erro) {
            logger.error(getClass(), "Evento de " + origem + " ignorado: dados inválidos", erro);
        }
    }

    private void ignorar(String tipo) {
        logger.info(getClass(), "Evento " + tipo + " ignorado");
    }

    @FunctionalInterface
    private interface Acao {
        void executar(String tipo, String id, JsonNode dados);
    }
}
