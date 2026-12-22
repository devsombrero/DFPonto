package br.com.devsombrero.dfponto.srv.escala;

import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala.EscalaDocument;
import br.com.devsombrero.dfponto.srv.escala.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
import br.com.devsombrero.dfponto.srv.escala.support.TestcontainersConfiguration;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class EscalaApiIntegrationTest {

    private static final String URL = "/api/v1/escalas";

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
    void cicloCompletoComReplicasRecebidasPeloKafka() throws Exception {
        String sufixo = UUID.randomUUID().toString();
        String vinculo = "v-" + sufixo, jornada = "j-" + sufixo;
        publicar("vinculo.eventos", "VINCULO_CRIADO", vinculo, "{\"matricula\":\"M1\",\"status\":\"ATIVO\"}");
        publicar("jornada.eventos", "JORNADA_CRIADA", jornada, "{\"descricao\":\"Comercial\"}");
        aguardarReplica(TipoReferencia.VINCULO, vinculo, true);
        aguardarReplica(TipoReferencia.JORNADA, jornada, true);

        String body = mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(EscalaFixture.json(vinculo, jornada, "2026-01-05")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(EscalaFixture.json(vinculo, jornada, "2026-03-01")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O período informado se sobrepõe a outra escala do vínculo"));
        mockMvc.perform(patch(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataFim\": \"2026-02-28\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jornadaId").value(jornada));
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(EscalaFixture.json(vinculo, jornada, "2026-03-01")))
                .andExpect(status().isCreated());
        mockMvc.perform(get(URL + "/vinculo").param("vinculoId", vinculo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].dataInicio").value("2026-03-01"));
        mockMvc.perform(get(URL + "/vigente").param("vinculoId", vinculo).param("data", "2026-02-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mockMvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get(URL + "/{id}", id)).andExpect(status().isNotFound());

        assertThat(tiposPublicadosPara(id)).containsSubsequence(
                "ESCALA_CRIADA", "ESCALA_ATUALIZADA", "ESCALA_REMOVIDA");

        publicar("vinculo.eventos", "VINCULO_DESLIGADO", vinculo, "{\"matricula\":\"M1\",\"status\":\"DESLIGADO\"}");
        aguardarReplica(TipoReferencia.VINCULO, vinculo, false);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(EscalaFixture.json(vinculo, jornada, "2027-01-01")))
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
            consumer.subscribe(List.of("escala.eventos"));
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
    void indiceUnicoDeInicioDeveSerCriado() {
        assertThat(mongoTemplate.indexOps(EscalaDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.getName()).isEqualTo(EscalaDocument.INDICE_VINCULO_INICIO);
                    assertThat(indice.isUnique()).isTrue();
                });
    }
}
