package br.com.devsombrero.dfponto.srv.departamento;

import br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento.DepartamentoMongoRepository;
import br.com.devsombrero.dfponto.srv.departamento.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import br.com.devsombrero.dfponto.srv.departamento.support.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento.DepartamentoDocument;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DepartamentoApiIntegrationTest {

    private static final String URL = "/api/v1/departamentos";
    private static final String TOPICO = "departamento.eventos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DepartamentoMongoRepository repository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaContainer kafkaContainer;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void cicloCompletoDoDepartamentoPublicaEventos() throws Exception {
        String body = mockMvc.perform(post(URL)
                        .header(CorrelationIdFilter.HEADER_NAME, "teste-integracao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, "teste-integracao"))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(DepartamentoFixture.NOME));

        mockMvc.perform(get(URL + "/codigo").param("codigo", DepartamentoFixture.CODIGO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(patch(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"centroCusto\": \"CC-200\", \"status\": \"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.centroCusto").value("CC-200"))
                .andExpect(jsonPath("$.status").value("INATIVO"))
                .andExpect(jsonPath("$.codigo").value(DepartamentoFixture.CODIGO));

        mockMvc.perform(get(URL).param("status", "ATIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(0)));

        mockMvc.perform(get(URL).param("status", "INATIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.totalElementos").value(1));

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNotFound());

        assertThat(tiposPublicadosPara(id))
                .containsSubsequence("DEPARTAMENTO_CRIADO", "DEPARTAMENTO_ATUALIZADO", "DEPARTAMENTO_REMOVIDO");
    }

    @Test
    void atualizarComCodigoDeOutroDepartamentoDeveRetornar422() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonValido()))
                .andExpect(status().isCreated());

        String body = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DepartamentoFixture.jsonComCodigo("RH01")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String idOutro = JsonPath.read(body, "$.id");

        mockMvc.perform(patch(URL + "/{id}", idOutro)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\": \"TI01\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe outro departamento cadastrado com o código: TI01"));
    }

    private List<String> tiposPublicadosPara(String id) {
        kafkaTemplate.flush();

        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "teste-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class
        );

        List<String> tipos = new ArrayList<>();
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(config)) {
            consumer.subscribe(List.of(TOPICO));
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
    void indiceUnicoDeCodigoDeveSerCriado() {
        assertThat(mongoTemplate.indexOps(DepartamentoDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.isUnique()).isTrue();
                    assertThat(indice.getIndexFields())
                            .anySatisfy(campo -> assertThat(campo.getKey()).isEqualTo("codigo"));
                });
    }
}
