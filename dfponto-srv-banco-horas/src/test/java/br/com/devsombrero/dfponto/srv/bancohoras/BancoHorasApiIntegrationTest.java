package br.com.devsombrero.dfponto.srv.bancohoras;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;
import java.util.function.BooleanSupplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BancoHorasApiIntegrationTest {

    private static final String URL = "/api/v1/banco-horas";

    @Autowired private MockMvc mockMvc;
    @Autowired private VinculoReplicaOutputPort vinculos;
    @Autowired private LancamentoPersistenceOutputPort lancamentos;
    @Autowired private KafkaTemplate<String, String> kafkaTemplate;
    @Autowired private JsonMapper jsonMapper;

    private void publicar(String topico, String tipo, String id, String dados) {
        kafkaTemplate.send(topico, id, "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id
                + "\",\"ocorridoEm\":\"2026-01-10T08:30:00\",\"dados\":" + dados + "}");
    }

    private void apuracao(String tipo, String vinculo, String data, int saldo) {
        publicar("apuracao.eventos", tipo, vinculo + "_" + data, "{\"vinculoId\":\"" + vinculo + "\",\"data\":\""
                + data + "\",\"saldoMinutos\":" + saldo + "}");
    }

    private static void aguardar(String descricao, BooleanSupplier condicao) throws InterruptedException {
        long limite = System.currentTimeMillis() + 60_000;
        while (!condicao.getAsBoolean()) {
            assertThat(System.currentTimeMillis()).as(descricao).isLessThan(limite);
            Thread.sleep(200);
        }
    }

    private void aguardarSaldo(String vinculo, long saldo) throws InterruptedException {
        aguardar("saldo " + saldo, () -> lancamentos.saldo(vinculo) == saldo);
    }

    private String lancar(String vinculo, String tipo, int minutos) {
        return "{\"vinculoId\":\"" + vinculo + "\",\"data\":\"2026-01-14\",\"tipo\":\"" + tipo
                + "\",\"minutos\":" + minutos + ",\"justificativa\":\"Acordo com o gestor\"}";
    }

    @Test
    void apuracoesELancamentosManuaisDevemCompororOExtrato() throws Exception {
        String vinculo = "v-" + UUID.randomUUID();
        publicar("vinculo.eventos", "VINCULO_CRIADO", vinculo, "{\"status\":\"ATIVO\"}");
        aguardar("réplica do vínculo", () -> vinculos.buscar(vinculo).isPresent());

        apuracao("APURACAO_CALCULADA", vinculo, "2026-01-12", 30);
        apuracao("APURACAO_CALCULADA", vinculo, "2026-01-13", -20);
        aguardarSaldo(vinculo, 10);
        apuracao("APURACAO_CALCULADA", vinculo, "2026-01-12", 45);
        aguardarSaldo(vinculo, 25);

        mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.APPLICATION_JSON)
                        .content(lancar(vinculo, "PAGAMENTO", 26)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Saldo insuficiente: 25 minutos disponíveis"));
        String compensacao = mockMvc.perform(post(URL + "/lancamentos").contentType(MediaType.APPLICATION_JSON)
                        .content(lancar(vinculo, "COMPENSACAO", 20)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.minutos").value(-20))
                .andReturn().getResponse().getContentAsString();
        String compensacaoId = jsonMapper.readTree(compensacao).path("id").asString();

        mockMvc.perform(get(URL + "/saldo").param("vinculoId", vinculo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoMinutos").value(5));
        mockMvc.perform(get(URL + "/extrato").param("vinculoId", vinculo)
                        .param("dataInicio", "2026-01-13").param("dataFim", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoAnterior").value(45))
                .andExpect(jsonPath("$.lancamentos", hasSize(2)))
                .andExpect(jsonPath("$.lancamentos[0].lancamento.tipo").value("DEBITO"))
                .andExpect(jsonPath("$.lancamentos[0].saldoAcumulado").value(25))
                .andExpect(jsonPath("$.lancamentos[1].lancamento.tipo").value("COMPENSACAO"))
                .andExpect(jsonPath("$.saldoFinal").value(5));

        String automatico = Lancamento.idAutomatico(vinculo + "_2026-01-12");
        mockMvc.perform(get(URL + "/lancamentos/{id}", automatico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("CREDITO"))
                .andExpect(jsonPath("$.minutos").value(45));
        mockMvc.perform(delete(URL + "/lancamentos/{id}", automatico))
                .andExpect(status().isUnprocessableContent());
        mockMvc.perform(delete(URL + "/lancamentos/{id}", compensacaoId))
                .andExpect(status().isNoContent());

        apuracao("APURACAO_REMOVIDA", vinculo, "2026-01-13", -20);
        aguardarSaldo(vinculo, 45);
        apuracao("APURACAO_CALCULADA", vinculo, "2026-01-12", 0);
        aguardarSaldo(vinculo, 0);
        mockMvc.perform(get(URL + "/lancamentos/{id}", automatico))
                .andExpect(status().isNotFound());
    }
}
