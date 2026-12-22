package br.com.devsombrero.dfponto.srv.jornada;

import br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada.JornadaMongoRepository;
import br.com.devsombrero.dfponto.srv.jornada.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import br.com.devsombrero.dfponto.srv.jornada.support.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada.JornadaDocument;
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
class JornadaApiIntegrationTest {

    private static final String URL = "/api/v1/jornadas";
    private static final String TOPICO = "jornada.eventos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JornadaMongoRepository repository;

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
    void cicloCompletoDaJornadaPublicaEventos() throws Exception {
        String body = mockMvc.perform(post(URL)
                        .header(CorrelationIdFilter.HEADER_NAME, "teste-integracao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, "teste-integracao"))
                .andExpect(jsonPath("$.cargaSemanalMinutos").value(2640))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.json("COMERCIAL 44H")))
                .andExpect(status().isUnprocessableContent());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dias[6].folga").value(true));

        mockMvc.perform(get(URL + "/descricao").param("descricao", "comercial 44h"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(get(URL).param("tamanhoPagina", "10").param("paginaAtual", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.totalElementos").value(1));

        mockMvc.perform(patch(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toleranciaMinutos\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toleranciaMinutos").value(5))
                .andExpect(jsonPath("$.descricao").value(JornadaFixture.DESCRICAO))
                .andExpect(jsonPath("$.dias", hasSize(7)));

        mockMvc.perform(patch(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dias\": " + JornadaFixture.jsonDias().replace("\"folga\":true", "\"folga\":false,\"entrada\":\"08:00\",\"saida\":\"09:00\"") + "}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("A jornada deve ter ao menos um dia de folga (DSR)"));

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNotFound());

        assertThat(tiposPublicadosPara(id))
                .containsSubsequence("JORNADA_CRIADA", "JORNADA_ATUALIZADA", "JORNADA_REMOVIDA");
    }

    @Test
    void atualizarComDescricaoDeOutraJornadaDeveRetornar422() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.jsonValido()))
                .andExpect(status().isCreated());

        String body = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JornadaFixture.json("Noturna")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String idOutra = JsonPath.read(body, "$.id");

        mockMvc.perform(patch(URL + "/{id}", idOutra)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\": \"comercial 44H\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe outra jornada cadastrada com a descrição: comercial 44H"));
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
    void indiceUnicoDeDescricaoDeveSerCriado() {
        assertThat(mongoTemplate.indexOps(JornadaDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.isUnique()).isTrue();
                    assertThat(indice.getIndexFields()).anySatisfy(campo -> assertThat(campo.getKey()).isEqualTo("descricaoNormalizada"));
                });
    }
}
