package br.com.devsombrero.dfponto.srv.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao.MarcacaoDocument;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao.RegistrarMarcacaoUseCase;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import br.com.devsombrero.dfponto.srv.marcacao.support.TestcontainersConfiguration;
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
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.kafka.KafkaContainer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class MarcacaoApiIntegrationTest {

    private static final String URL = "/api/v1/marcacoes";

    @Autowired private MockMvc mockMvc;
    @Autowired private VinculoReplicaOutputPort vinculos;
    @Autowired private MongoTemplate mongoTemplate;
    @Autowired private KafkaTemplate<String, String> kafkaTemplate;
    @Autowired private KafkaContainer kafkaContainer;

    private void publicarVinculo(String tipo, String id, String status) {
        kafkaTemplate.send("vinculo.eventos", id, "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id
                + "\",\"ocorridoEm\":\"2026-01-10T08:30:00\",\"dados\":{\"matricula\":\"M1\","
                + "\"dataAdmissao\":\"2026-01-05\",\"status\":\"" + status + "\"}}");
    }

    private void aguardarReplica(String id, boolean ativo) throws InterruptedException {
        long limite = System.currentTimeMillis() + 60_000;
        while (vinculos.buscar(id).filter(v -> v.ativo() == ativo).isEmpty()) {
            assertThat(System.currentTimeMillis()).as("réplica do vínculo " + id).isLessThan(limite);
            Thread.sleep(200);
        }
    }

    private ResultActions registrar(String vinculo, String dataHora, String origem) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                .content(MarcacaoFixture.json(vinculo, dataHora, origem)));
    }

    @Test
    void cicloCompletoComVinculoRecebidoPeloKafka() throws Exception {
        String vinculo = "v-" + UUID.randomUUID();
        publicarVinculo("VINCULO_CRIADO", vinculo, "ATIVO");
        aguardarReplica(vinculo, true);

        String body = registrar(vinculo, "2026-01-10T08:00:30", "REP")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nsr").value(1))
                .andExpect(jsonPath("$.dataHora", startsWith("2026-01-10T08:00")))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        registrar(vinculo, "2026-01-10T08:00:59", "WEB")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value(RegistrarMarcacaoUseCase.MENSAGEM_MINUTO_DUPLICADO));
        registrar(vinculo, "2026-01-10T12:00:00", "MOBILE")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nsr").value(2));
        registrar(vinculo, "2026-01-10T13:00:00", "AJUSTE")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Marcação de AJUSTE exige justificativa"));
        registrar(vinculo, "2026-01-04T08:00:00", "REP")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("A marcação não pode ser anterior à admissão do vínculo"));

        mockMvc.perform(patch(URL + "/{id}/desconsideracao", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"justificativa\": \"Batida duplicada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DESCONSIDERADA"))
                .andExpect(jsonPath("$.motivoDesconsideracao").value("Batida duplicada"));
        registrar(vinculo, "2026-01-10T08:00:00", "REP")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nsr").value(3));
        mockMvc.perform(get(URL).param("vinculoId", vinculo).param("dataInicio", "2026-01-10").param("dataFim", "2026-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(3)))
                .andExpect(jsonPath("$.conteudo[0].nsr").value(1))
                .andExpect(jsonPath("$.conteudo[1].nsr").value(3))
                .andExpect(jsonPath("$.conteudo[2].nsr").value(2));
        mockMvc.perform(get(URL).param("vinculoId", vinculo).param("dataInicio", "2026-01-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(0)));

        assertThat(tiposPublicadosPara(id)).containsSubsequence("MARCACAO_REGISTRADA", "MARCACAO_DESCONSIDERADA");

        publicarVinculo("VINCULO_DESLIGADO", vinculo, "DESLIGADO");
        aguardarReplica(vinculo, false);
        registrar(vinculo, "2026-01-11T08:00:00", "REP")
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
            consumer.subscribe(List.of("marcacao.eventos"));
            long limite = System.currentTimeMillis() + 30_000;
            while (tipos.size() < 2 && System.currentTimeMillis() < limite) {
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
        assertThat(mongoTemplate.indexOps(MarcacaoDocument.class).getIndexInfo())
                .filteredOn(indice -> indice.getName().startsWith("uk_marcacao_"))
                .hasSize(2)
                .allSatisfy(indice -> assertThat(indice.isUnique()).isTrue());
    }
}
