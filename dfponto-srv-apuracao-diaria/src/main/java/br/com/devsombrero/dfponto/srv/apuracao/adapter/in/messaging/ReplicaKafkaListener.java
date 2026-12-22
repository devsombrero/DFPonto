package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.replica.SincronizarReplicasInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.DiaJornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.JornadaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.VinculoReplica;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReplicaKafkaListener {

    private final SincronizarReplicasInputPort sincronizar;
    private final JsonMapper jsonMapper;
    private final LoggerOutputPort logger;

    public ReplicaKafkaListener(
            final SincronizarReplicasInputPort sincronizar,
            final JsonMapper jsonMapper,
            final LoggerOutputPort logger
    ) {
        this.sincronizar = sincronizar;
        this.jsonMapper = jsonMapper;
        this.logger = logger;
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.vinculo}")
    public void consumirVinculo(String mensagem) {
        processar("vínculo", mensagem, (tipo, id, dados) -> {
            if (tipo.equals("VINCULO_REMOVIDO")) {
                sincronizar.removerVinculo(id);
            } else if (tipo.startsWith("VINCULO_")) {
                sincronizar.atualizarVinculo(new VinculoReplica(id, data(dados, "dataAdmissao"), data(dados, "dataDemissao")));
            } else {
                ignorar(tipo);
            }
        });
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.jornada}")
    public void consumirJornada(String mensagem) {
        processar("jornada", mensagem, (tipo, id, dados) -> {
            if (tipo.equals("JORNADA_REMOVIDA")) {
                sincronizar.removerJornada(id);
            } else if (tipo.equals("JORNADA_CRIADA") || tipo.equals("JORNADA_ATUALIZADA")) {
                List<DiaJornadaReplica> dias = new ArrayList<>();
                for (JsonNode dia : dados.path("dias")) {
                    dias.add(new DiaJornadaReplica(
                            DayOfWeek.valueOf(dia.path("diaSemana").asString("")),
                            dia.path("folga").asBoolean(false),
                            hora(dia, "entrada"),
                            hora(dia, "saidaIntervalo"),
                            hora(dia, "retornoIntervalo"),
                            hora(dia, "saida")
                    ));
                }
                sincronizar.atualizarJornada(new JornadaReplica(id, dados.path("toleranciaMinutos").asInt(0), dias));
            } else {
                ignorar(tipo);
            }
        });
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.escala}")
    public void consumirEscala(String mensagem) {
        processar("escala", mensagem, (tipo, id, dados) -> {
            if (tipo.equals("ESCALA_REMOVIDA")) {
                sincronizar.removerEscala(id);
            } else if (tipo.equals("ESCALA_CRIADA") || tipo.equals("ESCALA_ATUALIZADA")) {
                sincronizar.atualizarEscala(new EscalaReplica(id, texto(dados, "vinculoId"), texto(dados, "jornadaId"),
                        obrigatoria(data(dados, "dataInicio")), data(dados, "dataFim")));
            } else {
                ignorar(tipo);
            }
        });
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.marcacao}")
    public void consumirMarcacao(String mensagem) {
        processar("marcação", mensagem, (tipo, id, dados) -> {
            if (!tipo.equals("MARCACAO_REGISTRADA") && !tipo.equals("MARCACAO_DESCONSIDERADA")) {
                ignorar(tipo);
                return;
            }
            String dataHora = texto(dados, "dataHora");
            MarcacaoReplica marcacao = new MarcacaoReplica(id, texto(dados, "vinculoId"), LocalDateTime.parse(dataHora).truncatedTo(ChronoUnit.MINUTES));
            if (tipo.equals("MARCACAO_REGISTRADA") && "VALIDA".equals(dados.path("status").asString(""))) {
                sincronizar.registrarMarcacao(marcacao);
            } else {
                sincronizar.removerMarcacao(marcacao);
            }
        });
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.afastamento}")
    public void consumirAfastamento(String mensagem) {
        processar("afastamento", mensagem, (tipo, id, dados) -> sincronizarPeriodo(tipo, id, dados,
                TipoPeriodo.AFASTAMENTO, "AFASTAMENTO_REGISTRADO", "AFASTAMENTO_ATUALIZADO",
                "AFASTAMENTO_CANCELADO", "ATIVO"));
    }

    @KafkaListener(topics = "${dfponto.kafka.consumo.ferias}")
    public void consumirFerias(String mensagem) {
        processar("férias", mensagem, (tipo, id, dados) -> sincronizarPeriodo(tipo, id, dados,
                TipoPeriodo.FERIAS, "FERIAS_PROGRAMADAS", "FERIAS_ALTERADAS", "FERIAS_CANCELADAS", "PROGRAMADA"));
    }

    private void sincronizarPeriodo(
            String tipo,
            String id,
            JsonNode dados,
            TipoPeriodo tipoPeriodo,
            String registrado,
            String atualizado,
            String cancelado,
            String statusVigente
    ) {
        if (tipo.equals(cancelado)) {
            sincronizar.removerPeriodo(id);
        } else if (!tipo.equals(registrado) && !tipo.equals(atualizado)) {
            ignorar(tipo);
        } else if (statusVigente.equals(dados.path("status").asString(""))) {
            sincronizar.atualizarPeriodo(new PeriodoReplica(id, texto(dados, "vinculoId"), tipoPeriodo,
                    obrigatoria(data(dados, "dataInicio")), data(dados, "dataFim")));
        } else {
            sincronizar.removerPeriodo(id);
        }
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

    private static String texto(JsonNode dados, String campo) {
        String valor = dados.path(campo).asString("");
        if (valor.isBlank()) {
            throw new IllegalArgumentException("Campo obrigatório ausente: " + campo);
        }
        return valor;
    }

    private static LocalDate data(JsonNode dados, String campo) {
        String valor = dados.path(campo).asString(null);
        return valor == null ? null : LocalDate.parse(valor);
    }

    private static LocalDate obrigatoria(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("Data de início obrigatória");
        }
        return data;
    }

    private static LocalTime hora(JsonNode dia, String campo) {
        String valor = dia.path(campo).asString(null);
        return valor == null ? null : LocalTime.parse(valor);
    }

    @FunctionalInterface
    private interface Acao {
        void executar(String tipo, String id, JsonNode dados);
    }
}
