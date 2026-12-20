package br.com.devsombrero.dfponto.srv.cargo.config;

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
                        .title("DFPonto - msCargo API")
                        .description("""
                                # msCargo - Cargo

                                Serviço do DFPonto responsável pelo cadastro dos cargos.
                                Cada alteração é publicada no tópico Kafka `cargo.eventos`.

                                ## Funcionalidades

                                - Cadastro de cargos com código CBO.
                                - Consulta por ID e paginada, com filtro opcional por status.
                                - Atualização parcial dos dados e do status.
                                - Exclusão de cargos.

                                ## Regras de negócio

                                - Não permitir dois cargos com o mesmo nome, sem diferenciar maiúsculas e minúsculas.
                                - O CBO deve ter 6 dígitos.
                                - Todo cargo é cadastrado com status ATIVO.
                                - Cadastro, atualização e exclusão publicam os eventos
                                  CARGO_CRIADO, CARGO_ATUALIZADO e CARGO_REMOVIDO.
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