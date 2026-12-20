package br.com.devsombrero.dfponto.srv.trabalhador;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository.CadastroColaboradorRepository;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository.ColaboradorRepository;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TestcontainersConfiguration;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import com.jayway.jsonpath.JsonPath;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TrabalhadorApiIntegrationTest {

    private static final String URL = "/api/v1/colaboradores";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ColaboradorRepository repository;
    @Autowired
    private CadastroColaboradorRepository cadastroRepository;
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    @Autowired
    private KafkaContainer kafkaContainer;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
        cadastroRepository.deleteAll();
    }

    private String json(String body) {
        return body.replace('\'', '"');
    }

    private String cadastrar(String cpf) throws Exception {
        String inicio = mockMvc.perform(post(URL)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String cadastroId = JsonPath.read(inicio, "$.cadastroId");
        mockMvc.perform(patch(URL + "/dados-pessoais").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cadastroId':'" + cadastroId + "','nome':'Maria da Silva','cpf':{'cpf':'" + cpf
                                + "'},'pisPasep':{'pisPasep':'" + TrabalhadorFixture.PIS + "'}}")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapaCadastro").value("CONTATOS"));
        mockMvc.perform(patch(URL + "/contatos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cadastroId':'" + cadastroId + "','contatos':{'celular':'11999990000'}}")))
                .andExpect(status().isOk());
        mockMvc.perform(patch(URL + "/enderecos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cadastroId':'" + cadastroId + "','endereco':{'cidade':'São Paulo','uf':'SP'}}")))
                .andExpect(status().isOk());
        mockMvc.perform(patch(URL + "/documentos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cadastroId':'" + cadastroId + "','documentos':{'ctpsNumero':'123'}}")))
                .andExpect(status().isOk());
        String fim = mockMvc.perform(patch(URL + "/finalizacao").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cadastroId':'" + cadastroId + "'}")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etapaCadastro").value("FINALIZADO"))
                .andReturn().getResponse().getContentAsString();
        assertThat(cadastroRepository.findById(cadastroId)).isEmpty();
        return JsonPath.read(fim, "$.cadastroId");
    }

    @Test
    void cicloCompletoDoColaboradorPublicaEventos() throws Exception {
        String id = cadastrar(TrabalhadorFixture.CPF);

        mockMvc.perform(get(URL + "/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.endereco.cidade").value("São Paulo"));
        mockMvc.perform(get(URL).param("nome", "silva")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalConteudo").value(1));
        mockMvc.perform(patch(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'endereco':{'cidade':'Brasília','uf':'DF'},'status':'INATIVO'}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endereco.cidade").value("Brasília"))
                .andExpect(jsonPath("$.contatos.celular").value("11999990000"))
                .andExpect(jsonPath("$.status").value("INATIVO"));
        mockMvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get(URL + "/{id}", id)).andExpect(status().isNotFound());

        assertThat(tiposPublicadosPara(id))
                .containsSubsequence("TRABALHADOR_CRIADO", "TRABALHADOR_ATUALIZADO", "TRABALHADOR_REMOVIDO");
    }

    @Test
    void cpfDuplicadoDeveRetornar422() throws Exception {
        cadastrar(TrabalhadorFixture.CPF);
        String outro = cadastrar(TrabalhadorFixture.OUTRO_CPF);
        String inicio = mockMvc.perform(post(URL)).andReturn().getResponse().getContentAsString();

        mockMvc.perform(patch(URL + "/dados-pessoais").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cadastroId':'" + JsonPath.read(inicio, "$.cadastroId")
                                + "','nome':'Outra','cpf':{'cpf':'" + TrabalhadorFixture.CPF + "'}}")))
                .andExpect(status().isUnprocessableContent());
        mockMvc.perform(patch(URL + "/{id}", outro).contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'cpf':{'cpf':'" + TrabalhadorFixture.CPF + "'}}")))
                .andExpect(status().isUnprocessableContent());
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
            consumer.subscribe(List.of("trabalhador.eventos"));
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
}
