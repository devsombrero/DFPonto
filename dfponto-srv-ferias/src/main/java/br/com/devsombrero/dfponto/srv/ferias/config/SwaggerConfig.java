package br.com.devsombrero.dfponto.srv.ferias.config;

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
                        .title("DFPonto - msFerias API")
                        .description("""
                                # msFerias - Férias

                                Serviço do DFPonto que programa as férias de cada vínculo. Cada alteração é
                                publicada no tópico Kafka `ferias.eventos`, consumido pela apuração diária.

                                ## Funcionalidades
                                - Programação de férias (vínculo, período aquisitivo, início, dias, abono e observação).
                                - Consulta por ID, por vínculo e paginada.
                                - Alteração parcial e cancelamento com motivo.

                                ## Regras de negócio (CLT arts. 130, 134 e 143)
                                - O vínculo deve existir e estar ATIVO. Esse dado chega pelo tópico `vinculo.eventos`.
                                - As férias só começam depois de completado o período aquisitivo de 12 meses.
                                - Cada período tem de 5 a 30 dias, e o abono pecuniário vai de 0 a 10 dias.
                                - Por período aquisitivo: no máximo 3 períodos, até 30 dias somando o abono,
                                  até 10 dias de abono, e um dos períodos com pelo menos 14 dias.
                                - Férias programadas de um mesmo vínculo não podem se sobrepor.
                                - O vínculo não pode ser alterado, e férias canceladas não podem ser alteradas.
                                - Eventos publicados: FERIAS_PROGRAMADAS, FERIAS_ALTERADAS e FERIAS_CANCELADAS.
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