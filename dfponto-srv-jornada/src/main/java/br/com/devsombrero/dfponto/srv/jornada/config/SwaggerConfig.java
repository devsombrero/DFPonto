package br.com.devsombrero.dfponto.srv.jornada.config;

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
                        .title("DFPonto - msJornada API")
                        .description("""
                                # msJornada - Jornada padrão

                                Serviço do DFPonto responsável pelas jornadas padrão semanais.
                                Cada alteração é publicada no tópico Kafka `jornada.eventos`.

                                ## Funcionalidades

                                - Cadastro de jornadas com os horários dos 7 dias da semana.
                                - Consulta por ID, por descrição e paginada.
                                - Atualização parcial; `dias` substitui a semana inteira.
                                - Exclusão de jornadas.

                                ## Regras de negócio

                                - Descrição única, sem diferenciar maiúsculas e minúsculas.
                                - Tolerância diária de 0 a 10 minutos (CLT, art. 58, § 1º).
                                - Dia de trabalho com entrada e saída, horários em ordem e sem virar o dia.
                                - No máximo 8 horas por dia e 44 horas (2640 minutos) por semana.
                                - Acima de 6 horas: intervalo de 1 a 2 horas; acima de 4 horas: ao menos 15 minutos.
                                - Ao menos um dia de folga (DSR) por semana.
                                - Cadastro, atualização e exclusão publicam os eventos
                                  JORNADA_CRIADA, JORNADA_ATUALIZADA e JORNADA_REMOVIDA.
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