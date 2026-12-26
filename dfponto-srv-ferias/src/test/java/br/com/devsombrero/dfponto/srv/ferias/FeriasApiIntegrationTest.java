package br.com.devsombrero.dfponto.srv.ferias;

import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias.FeriasDocument;
import br.com.devsombrero.dfponto.srv.ferias.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
import br.com.devsombrero.dfponto.srv.ferias.support.TestcontainersConfiguration;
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
class FeriasApiIntegrationTest {

    private static final String URL = "/api/v1/ferias";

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
                        .content(FeriasFixture.json(vinculo, "2025-01-02", "2026-01-05", 20, 0)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROGRAMADA"))
                .andExpect(jsonPath("$.dataFim").value("2026-01-24"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(FeriasFixture.json(vinculo, "2025-01-02", "2026-01-20", 5, 0)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O período informado se sobrepõe a outras férias programadas do vínculo"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(FeriasFixture.json(vinculo, "2025-01-02", "2025-12-20", 5, 0)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("As férias só podem começar após o fim do período aquisitivo (2026-01-01)"));
        mockMvc.perform(patch(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dias\": 15}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataFim").value("2026-01-19"));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(FeriasFixture.json(vinculo, "2025-01-02", "2026-02-01", 10, 5)))
                .andExpect(status().isCreated());
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(FeriasFixture.json(vinculo, "2025-01-02", "2026-03-01", 5, 0)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("As férias do período aquisitivo passam de 30 dias, contando o abono: 35"));
        mockMvc.perform(patch(URL + "/{id}/cancelamento", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Remarcadas\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"))
                .andExpect(jsonPath("$.motivoCancelamento").value("Remarcadas"));
        mockMvc.perform(get(URL + "/vinculo").param("vinculoId", vinculo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].dataInicio").value("2026-02-01"));

        assertThat(tiposPublicadosPara(id)).containsSubsequence(
                "FERIAS_PROGRAMADAS", "FERIAS_ALTERADAS", "FERIAS_CANCELADAS");

        publicar("vinculo.eventos", "VINCULO_DESLIGADO", vinculo, "{\"matricula\":\"M1\",\"status\":\"DESLIGADO\"}");
        aguardarReplica(TipoReferencia.VINCULO, vinculo, false);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(FeriasFixture.json(vinculo, "2026-01-02", "2027-02-01", 10, 0)))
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
            consumer.subscribe(List.of("ferias.eventos"));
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
        assertThat(mongoTemplate.indexOps(FeriasDocument.class).getIndexInfo())
                .anySatisfy(indice -> assertThat(indice.getName()).isEqualTo("idx_ferias_vinculo_inicio"));
    }
}
