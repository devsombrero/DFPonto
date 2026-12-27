package br.com.devsombrero.dfponto.srv.bancohoras.config;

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
                        .title("DFPonto - msBancoHoras API")
                        .description("""
                                # msBancoHoras - Extrato do banco de horas

                                Mantém os lançamentos do banco de horas de cada vínculo e calcula extrato e saldo.

                                ## Lançamentos automáticos

                                Cada APURACAO_CALCULADA com saldo diferente de zero gera um lançamento CREDITO (saldo
                                positivo) ou DEBITO (saldo negativo) para o vínculo e a data. Um novo cálculo do mesmo
                                dia substitui o lançamento anterior; saldo zero ou APURACAO_REMOVIDA remove o
                                lançamento (LANCAMENTO_REMOVIDO). Lançamentos automáticos não podem ser removidos pela API.

                                ## Lançamentos manuais

                                - Tipos: AJUSTE (minutos com sinal, diferente de zero), COMPENSACAO e PAGAMENTO
                                  (minutos positivos, debitados do saldo).
                                - Exigem justificativa, vínculo ATIVO e data que não seja futura.
                                - COMPENSACAO e PAGAMENTO não podem passar do saldo positivo atual.

                                ## Extrato

                                Saldo anterior ao período, lançamentos ordenados por data com saldo acumulado e saldo final.

                                ## Kafka

                                Consome vinculo.eventos e apuracao.eventos e publica LANCAMENTO_REGISTRADO e
                                LANCAMENTO_REMOVIDO em banco-horas.eventos.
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
