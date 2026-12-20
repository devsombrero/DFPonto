package br.com.devsombrero.dfponto.srv.departamento.config;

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
                        .title("DFPonto - msDepartamento API")
                        .description("""
                                # msDepartamento - Departamento

                                Serviço do DFPonto responsável pelo cadastro dos departamentos.
                                Cada alteração é publicada no tópico Kafka `departamento.eventos`.

                                ## Funcionalidades

                                - Cadastro de departamentos com código e centro de custo.
                                - Consulta por ID, por código e paginada, com filtro opcional por status.
                                - Atualização parcial dos dados e do status.
                                - Exclusão de departamentos.

                                ## Regras de negócio

                                - Não permitir dois departamentos com o mesmo código.
                                - O código tem até 10 letras maiúsculas ou dígitos.
                                - O nome é obrigatório.
                                - Todo departamento é cadastrado com status ATIVO.
                                - Cadastro, atualização e exclusão publicam os eventos
                                  DEPARTAMENTO_CRIADO, DEPARTAMENTO_ATUALIZADO e DEPARTAMENTO_REMOVIDO.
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