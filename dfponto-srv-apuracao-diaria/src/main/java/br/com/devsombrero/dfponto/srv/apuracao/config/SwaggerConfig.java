package br.com.devsombrero.dfponto.srv.apuracao.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DFPonto - msApuracaoDiaria API")
                        .description("""
                                # msApuracaoDiaria - Cálculo diário

                                Calcula, para cada vínculo e data, os minutos previstos pela jornada da escala vigente,
                                os minutos trabalhados (pares de marcações entrada/saída) e o saldo do dia.

                                ## Situações

                                - **NORMAL**: dia de trabalho com marcações.
                                - **FALTA**: dia de trabalho sem marcações (saldo = -previsto).
                                - **FOLGA**: dia de folga da jornada (minutos trabalhados viram extras).
                                - **AFASTADO** / **FERIAS**: previsto 0 e saldo 0.

                                ## Regras

                                - Tolerância do art. 58, §1º da CLT: se cada marcação variar no máximo a tolerância da
                                  jornada e o total do dia não passar de 10 minutos, o saldo é 0.
                                - Número ímpar de marcações marca a apuração como inconsistente.
                                - Datas futuras e dias sem escala vigente não são apurados.
                                - Uma apuração por vínculo e data: cada recálculo atualiza a mesma apuração e publica
                                  APURACAO_CALCULADA.

                                ## Recálculo automático

                                Eventos de marcação, escala, afastamento e férias recalculam os dias afetados.
                                Todo dia às 00:30 o dia anterior é apurado para todos os vínculos, registrando
                                as faltas de quem não bateu ponto. Um dia que perde a escala vigente tem a apuração
                                removida (APURACAO_REMOVIDA). O reprocessamento manual aceita no máximo 62 dias.

                                ## Kafka

                                Consome vinculo.eventos, jornada.eventos, escala.eventos, marcacao.eventos,
                                afastamento.eventos e ferias.eventos e publica em apuracao.eventos.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Dev Sombrero")
                                .url("https://github.com/")
                        )
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")
                        )
                );
    }
}
