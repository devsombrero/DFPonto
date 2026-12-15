package br.com.devsombrero.dfponto.srv.empresa.config;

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
                        .title("DFPonto - msEmpresa API")
                        .description("""
                                # msEmpresa - Empregador

                                Serviço do DFPonto responsável pelo cadastro dos empregadores.
                                Cada alteração é publicada no tópico Kafka `empresa.eventos`.

                                ## Funcionalidades

                                - Cadastro de empresas.
                                - Consulta por ID, por CNPJ e paginada.
                                - Atualização parcial dos dados e do status.
                                - Exclusão de empresas.

                                ## Regras de negócio

                                - Não permitir CNPJ duplicado.
                                - Toda empresa é cadastrada com status ATIVA.
                                - Cadastro, atualização e exclusão publicam os eventos
                                  EMPRESA_CRIADA, EMPRESA_ATUALIZADA e EMPRESA_REMOVIDA.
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