package br.com.devsombrero.dfponto.srv.escala.config;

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
                        .title("DFPonto - msEscalaTrabalhador API")
                        .description("""
                                # msEscalaTrabalhador - Qual jornada ele segue

                                Serviço do DFPonto que define qual jornada padrão cada vínculo segue
                                em cada período. Cada alteração é publicada no tópico Kafka `escala.eventos`.

                                ## Funcionalidades

                                - Cadastro de escalas (vínculo, jornada e período).
                                - Consulta por ID, por vínculo, escala vigente em uma data e paginada.
                                - Atualização parcial e exclusão.

                                ## Regras de negócio

                                - O vínculo deve existir e estar ATIVO, e a jornada deve existir.
                                  Esses dados chegam pelos tópicos `vinculo.eventos` e `jornada.eventos`.
                                - A data de fim é opcional e não pode ser anterior à data de início.
                                - Os períodos das escalas de um mesmo vínculo não podem se sobrepor.
                                - O vínculo de uma escala não pode ser alterado.
                                - Com o vínculo inativo, a escala só pode ser encerrada (data de fim igual ou anterior).
                                - Eventos publicados: ESCALA_CRIADA, ESCALA_ATUALIZADA e ESCALA_REMOVIDA.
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