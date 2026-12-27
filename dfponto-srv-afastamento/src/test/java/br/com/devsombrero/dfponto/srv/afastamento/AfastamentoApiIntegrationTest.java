package br.com.devsombrero.dfponto.srv.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento.AfastamentoDocument;
import br.com.devsombrero.dfponto.srv.afastamento.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import br.com.devsombrero.dfponto.srv.afastamento.support.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.kafka.KafkaContainer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AfastamentoApiIntegrationTest {

    private static final String URL = "/api/v1/afastamentos";

    @Autowired private MockMvc mockMvc;
    @Autowired private ReferenciaPersistenceOutputPort referencias;
    @Autowired private MongoTemplate mongoTemplate;
    @Autowired private KafkaTemplate<String, String> kafkaTemplate;
    @Autowired private KafkaContainer kafkaContainer;

    private void publicar(String topico, String tipo, String id, String dados) {
        kafkaTemplate.send(topico, id, "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id
                + "\",\"ocorridoEm\":\"2026-01-10T08:30:00\",\"dados\":" + dados + "}");
    }

    private void aguardarReplica(TipoReferencia tipo, String id, boolean ativa) throws InterruptedException {
        long limite = System.currentTimeMillis() + 60_000;
        while (referencias.buscar(tipo, id).filter(r -> r.ativa() == ativa).isEmpty()) {
            assertThat(System.currentTimeMillis()).as("réplica " + tipo + " " + id).isLessThan(limite);
            Thread.sleep(200);
        }
    }

    @Test
    void cicloCompletoComReplicaRecebidaPeloKafka() throws Exception {
        String vinculo = "v-" + UUID.randomUUID();
        publicar("vinculo.eventos", "VINCULO_CRIADO", vinculo, "{\"matricula\":\"M1\",\"status\":\"ATIVO\"}");
        aguardarReplica(TipoReferencia.VINCULO, vinculo, true);

        String body = mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(AfastamentoFixture.json(vinculo, "ATESTADO_MEDICO", "2026-01-05", "2026-01-07", "J11")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(AfastamentoFixture.json(vinculo, "LICENCA_NOJO", "2026-01-07", "2026-01-08", "Z63")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O período informado se sobrepõe a outro afastamento ativo do vínculo"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(AfastamentoFixture.json(vinculo, "LICENCA_PATERNIDADE", "2026-02-01", "2026-02-10", "Z39")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O afastamento LICENCA_PATERNIDADE permite no máximo 5 dia(s)"));
        mockMvc.perform(patch(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataFim\": \"2026-01-06\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataFim").value("2026-01-06"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(AfastamentoFixture.json(vinculo, "LICENCA_NOJO", "2026-01-07", "2026-01-08", "Z63")))
                .andExpect(status().isCreated());
        mockMvc.perform(patch(URL + "/{id}/cancelamento", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Atestado rasurado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"))
                .andExpect(jsonPath("$.motivoCancelamento").value("Atestado rasurado"));
        mockMvc.perform(get(URL + "/vinculo").param("vinculoId", vinculo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].dataInicio").value("2026-01-07"));

        assertThat(tiposPublicadosPara(id)).containsSubsequence(
                "AFASTAMENTO_REGISTRADO", "AFASTAMENTO_ATUALIZADO", "AFASTAMENTO_CANCELADO");

        publicar("vinculo.eventos", "VINCULO_DESLIGADO", vinculo, "{\"matricula\":\"M1\",\"status\":\"DESLIGADO\"}");
        aguardarReplica(TipoReferencia.VINCULO, vinculo, false);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(AfastamentoFixture.json(vinculo, "OUTROS", "2027-01-01", "2027-01-02", "Z00")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Vínculo não encontrado ou inativo: " + vinculo));
    }

    private List<String> tiposPublicadosPara(String id) {
        kafkaTemplate.flush();
        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "teste-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        List<String> tipos = new ArrayList<>();
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(config)) {
            consumer.subscribe(List.of("afastamento.eventos"));
            long limite = System.currentTimeMillis() + 30_000;
            while (tipos.size() < 3 && System.currentTimeMillis() < limite) {
                for (ConsumerRecord<String, String> registro : consumer.poll(Duration.ofMillis(500))) {
                    if (id.equals(registro.key())) {
                        tipos.add(JsonPath.read(registro.value(), "$.tipo"));
                    }
                }
            }
        }
        return tipos;
    }

    @Test
    void indicePorVinculoDeveSerCriado() {
        assertThat(mongoTemplate.indexOps(AfastamentoDocument.class).getIndexInfo())
                .anySatisfy(indice -> assertThat(indice.getName()).isEqualTo("idx_afastamento_vinculo_inicio"));
    }
}
