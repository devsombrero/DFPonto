package br.com.devsombrero.dfponto.srv.empresa;

import br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa.EmpresaMongoRepository;
import br.com.devsombrero.dfponto.srv.empresa.config.CorrelationIdFilter;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
import br.com.devsombrero.dfponto.srv.empresa.support.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa.EmpresaDocument;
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
class EmpresaApiIntegrationTest {

    private static final String URL = "/api/v1/empresas";
    private static final String TOPICO = "empresa.eventos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmpresaMongoRepository repository;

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
    void cicloCompletoDaEmpresaPublicaEventos() throws Exception {
        String body = mockMvc.perform(post(URL)
                        .header(CorrelationIdFilter.HEADER_NAME, "teste-integracao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, "teste-integracao"))
                .andExpect(jsonPath("$.status").value("ATIVA"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonValido()))
                .andExpect(status().isUnprocessableContent());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razaoSocial").value("DF Ponto Ltda"));

        mockMvc.perform(get(URL + "/cnpj").param("cnpj", EmpresaFixture.CNPJ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(get(URL).param("tamanhoPagina", "10").param("paginaAtual", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.totalElementos").value(1));

        mockMvc.perform(patch(URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeFantasia\": \"DF Ponto Novo\", \"status\": \"INATIVA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeFantasia").value("DF Ponto Novo"))
                .andExpect(jsonPath("$.status").value("INATIVA"))
                .andExpect(jsonPath("$.cnpj").value(EmpresaFixture.CNPJ));

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNotFound());

        assertThat(tiposPublicadosPara(id))
                .containsSubsequence("EMPRESA_CRIADA", "EMPRESA_ATUALIZADA", "EMPRESA_REMOVIDA");
    }

    @Test
    void atualizarComCnpjDeOutraEmpresaDeveRetornar422() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonValido()))
                .andExpect(status().isCreated());

        String body = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmpresaFixture.jsonComCnpj("98765432000111")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String idOutra = JsonPath.read(body, "$.id");

        mockMvc.perform(patch(URL + "/{id}", idOutra)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cnpj\": \"" + EmpresaFixture.CNPJ + "\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem")
                        .value("Já existe outra empresa cadastrada com o CNPJ: " + EmpresaFixture.CNPJ));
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
    void indiceUnicoDeCnpjDeveSerCriado() {
        assertThat(mongoTemplate.indexOps(EmpresaDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.isUnique()).isTrue();
                    assertThat(indice.getIndexFields()).anySatisfy(campo -> assertThat(campo.getKey()).isEqualTo("cnpj"));
                });
    }
}
