package br.com.devsombrero.dfponto.srv.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo.VinculoDocument;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo.VinculoMongoRepository;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.referencia.ReferenciaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import br.com.devsombrero.dfponto.srv.vinculo.support.TestcontainersConfiguration;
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
class VinculoApiIntegrationTest {

    private static final String URL = "/api/v1/vinculos";

    @Autowired private MockMvc mockMvc;
    @Autowired private VinculoMongoRepository repository;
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

    private String json(String trab, String emp, String cargo, String dep, String matricula) {
        return VinculoFixture.json(trab, matricula)
                .replace(VinculoFixture.EMPRESA_ID, emp)
                .replace(VinculoFixture.CARGO_ID, cargo)
                .replace(VinculoFixture.DEPARTAMENTO_ID, dep);
    }

    @Test
    void cicloCompletoComReplicasRecebidasPeloKafka() throws Exception {
        String sufixo = UUID.randomUUID().toString();
        String trab = "t-" + sufixo, emp = "e-" + sufixo, cargo = "c-" + sufixo, dep = "d-" + sufixo;
        publicar("trabalhador.eventos", "TRABALHADOR_CRIADO", trab, "{\"nome\":\"Ana\",\"status\":\"ATIVO\"}");
        publicar("empresa.eventos", "EMPRESA_CRIADA", emp, "{\"razaoSocial\":\"DF\",\"status\":\"ATIVA\"}");
        publicar("cargo.eventos", "CARGO_CRIADO", cargo, "{\"nome\":\"Analista\",\"status\":\"ATIVO\"}");
        publicar("departamento.eventos", "DEPARTAMENTO_CRIADO", dep, "{\"nome\":\"TI\",\"status\":\"ATIVO\"}");
        aguardarReplica(TipoReferencia.TRABALHADOR, trab, true);
        aguardarReplica(TipoReferencia.EMPRESA, emp, true);
        aguardarReplica(TipoReferencia.CARGO, cargo, true);
        aguardarReplica(TipoReferencia.DEPARTAMENTO, dep, true);

        String body = mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(trab, emp, cargo, dep, "M1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(trab, emp, cargo, dep, "M2")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("O trabalhador já possui um vínculo ATIVO nesta empresa"));
        mockMvc.perform(get(URL + "/trabalhador").param("trabalhadorId", trab))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(patch(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salario\": 4200.50, \"status\": \"AFASTADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AFASTADO"))
                .andExpect(jsonPath("$.matricula").value("M1"));
        mockMvc.perform(patch(URL + "/{id}/desligamento", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataDemissao\": \"2026-06-30\", \"motivoDesligamento\": \"Pedido\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DESLIGADO"));
        mockMvc.perform(patch(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salario\": 5000}"))
                .andExpect(status().isUnprocessableContent());
        mockMvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get(URL + "/{id}", id)).andExpect(status().isNotFound());

        assertThat(tiposPublicadosPara(id)).containsSubsequence(
                "VINCULO_CRIADO", "VINCULO_ATUALIZADO", "VINCULO_DESLIGADO", "VINCULO_REMOVIDO");

        publicar("cargo.eventos", "CARGO_ATUALIZADO", cargo, "{\"nome\":\"Analista\",\"status\":\"INATIVO\"}");
        aguardarReplica(TipoReferencia.CARGO, cargo, false);
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(trab, emp, cargo, dep, "M3")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Cargo não encontrado ou inativo: " + cargo));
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
            consumer.subscribe(List.of("vinculo.eventos"));
            long limite = System.currentTimeMillis() + 30_000;
            while (tipos.size() < 4 && System.currentTimeMillis() < limite) {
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
    void indicesUnicosDevemSerCriados() {
        assertThat(mongoTemplate.indexOps(VinculoDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.getName()).isEqualTo(VinculoDocument.INDICE_VINCULO_ATIVO);
                    assertThat(indice.isUnique()).isTrue();
                    assertThat(indice.getPartialFilterExpression()).contains("ATIVO");
                });
        assertThat(mongoTemplate.indexOps(VinculoDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.getName()).isEqualTo("uk_vinculo_empresa_matricula");
                    assertThat(indice.isUnique()).isTrue();
                });
        assertThat(repository).isNotNull();
    }
}
