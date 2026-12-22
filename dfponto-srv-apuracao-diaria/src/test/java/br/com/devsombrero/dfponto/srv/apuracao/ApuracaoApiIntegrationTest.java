package br.com.devsombrero.dfponto.srv.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao.ApuracaoDocument;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.apuracao.ApuracaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.out.replica.ReplicaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.SituacaoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import br.com.devsombrero.dfponto.srv.apuracao.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApuracaoApiIntegrationTest {

    private static final String URL = "/api/v1/apuracoes";
    private static final LocalDate SEGUNDA = LocalDate.of(2026, 1, 12);

    @Autowired private MockMvc mockMvc;
    @Autowired private ReplicaPersistenceOutputPort replicas;
    @Autowired private ApuracaoPersistenceOutputPort apuracoes;
    @Autowired private MongoTemplate mongoTemplate;
    @Autowired private KafkaTemplate<String, String> kafkaTemplate;

    private void publicar(String topico, String tipo, String id, String dados) {
        kafkaTemplate.send(topico, id, "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id
                + "\",\"ocorridoEm\":\"2026-01-10T08:30:00\",\"dados\":" + dados + "}");
    }

    private static void aguardar(String descricao, BooleanSupplier condicao) throws InterruptedException {
        long limite = System.currentTimeMillis() + 60_000;
        while (!condicao.getAsBoolean()) {
            assertThat(System.currentTimeMillis()).as(descricao).isLessThan(limite);
            Thread.sleep(200);
        }
    }

    private void aguardarApuracao(String vinculo, Predicate<ApuracaoDiaria> condicao) throws InterruptedException {
        aguardar("apuração de " + vinculo, () -> apuracoes.buscarPorVinculoEData(vinculo, SEGUNDA).filter(condicao).isPresent());
    }

    private void marcar(String id, String vinculo, String tipo, String hora, String status) {
        publicar("marcacao.eventos", tipo, id, "{\"vinculoId\":\"" + vinculo + "\",\"dataHora\":\"2026-01-12T"
                + hora + ":00\",\"status\":\"" + status + "\"}");
    }

    private static String jornadaComercial() {
        StringBuilder dias = new StringBuilder();
        for (DayOfWeek dia : DayOfWeek.values()) {
            dias.append(dias.isEmpty() ? "" : ",").append(dia.getValue() <= 5
                    ? "{\"diaSemana\":\"" + dia + "\",\"folga\":false,\"entrada\":\"08:00\",\"saidaIntervalo\":\"12:00\","
                            + "\"retornoIntervalo\":\"13:00\",\"saida\":\"17:00\"}"
                    : "{\"diaSemana\":\"" + dia + "\",\"folga\":true}");
        }
        return "{\"toleranciaMinutos\":5,\"dias\":[" + dias + "]}";
    }

    @Test
    void eventosDevemRecalcularAApuracaoDoDia() throws Exception {
        String vinculo = "v-" + UUID.randomUUID();
        String jornada = "j-" + UUID.randomUUID();
        publicar("vinculo.eventos", "VINCULO_CRIADO", vinculo, "{\"dataAdmissao\":\"2026-01-05\",\"status\":\"ATIVO\"}");
        publicar("jornada.eventos", "JORNADA_CRIADA", jornada, jornadaComercial());
        aguardar("réplicas", () -> replicas.buscarVinculo(vinculo).isPresent() && replicas.buscarJornada(jornada).isPresent());
        publicar("escala.eventos", "ESCALA_CRIADA", "e-" + vinculo, "{\"vinculoId\":\"" + vinculo + "\",\"jornadaId\":\""
                + jornada + "\",\"dataInicio\":\"2026-01-12\",\"dataFim\":\"2026-01-16\"}");
        aguardarApuracao(vinculo, a -> a.situacao() == SituacaoApuracao.FALTA);

        marcar("m1-" + vinculo, vinculo, "MARCACAO_REGISTRADA", "08:02", "VALIDA");
        marcar("m2-" + vinculo, vinculo, "MARCACAO_REGISTRADA", "12:00", "VALIDA");
        marcar("m3-" + vinculo, vinculo, "MARCACAO_REGISTRADA", "13:00", "VALIDA");
        marcar("m4-" + vinculo, vinculo, "MARCACAO_REGISTRADA", "17:01", "VALIDA");
        aguardarApuracao(vinculo, a -> a.marcacoes().size() == 4);
        mockMvc.perform(get(URL).param("vinculoId", vinculo).param("data", "2026-01-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("NORMAL"))
                .andExpect(jsonPath("$.minutosTrabalhados").value(479))
                .andExpect(jsonPath("$.saldoMinutos").value(0));

        marcar("m4-" + vinculo, vinculo, "MARCACAO_DESCONSIDERADA", "17:01", "DESCONSIDERADA");
        aguardarApuracao(vinculo, ApuracaoDiaria::inconsistente);

        publicar("ferias.eventos", "FERIAS_PROGRAMADAS", "f-" + vinculo, "{\"vinculoId\":\"" + vinculo
                + "\",\"dataInicio\":\"2026-01-12\",\"dataFim\":\"2026-01-13\",\"status\":\"PROGRAMADA\"}");
        aguardarApuracao(vinculo, a -> a.situacao() == SituacaoApuracao.FERIAS);

        mockMvc.perform(post(URL + "/reprocessamento").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vinculoId\":\"" + vinculo + "\",\"dataInicio\":\"2026-01-11\",\"dataFim\":\"2026-01-14\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].situacao").value("FERIAS"))
                .andExpect(jsonPath("$[2].situacao").value("FALTA"));
        mockMvc.perform(get(URL).param("vinculoId", vinculo).param("dataInicio", "2026-01-12").param("dataFim", "2026-01-13"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(2)));
        mockMvc.perform(get(URL + "/{id}", ApuracaoDiaria.idPara(vinculo, SEGUNDA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoMinutos").value(0));
    }

    @Test
    void indiceUnicoDeveSerCriado() {
        assertThat(mongoTemplate.indexOps(ApuracaoDocument.class).getIndexInfo())
                .anySatisfy(indice -> {
                    assertThat(indice.getName()).isEqualTo(ApuracaoDocument.INDICE_VINCULO_DATA);
                    assertThat(indice.isUnique()).isTrue();
                });
    }
}
