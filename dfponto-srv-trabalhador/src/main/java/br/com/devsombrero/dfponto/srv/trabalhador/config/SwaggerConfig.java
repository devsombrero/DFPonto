package br.com.devsombrero.dfponto.srv.trabalhador.config;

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
                        .title("DFPonto - msTrabalhador API")
                        .description("""
                                # msTrabalhador - Quem é a pessoa

                                Serviço do DFPonto responsável pelo cadastro dos colaboradores.
                                Cada alteração em um colaborador ativo é publicada no tópico Kafka `trabalhador.eventos`.

                                ## Fluxo de cadastro

                                1. Iniciar cadastro
                                2. Dados pessoais
                                3. Contatos
                                4. Endereço
                                5. Documentos
                                6. Finalização

                                ## Regras de negócio

                                - O CPF deve ter dígitos verificadores válidos e não pode se repetir.
                                - O PIS/PASEP, quando informado, deve ter dígito verificador válido.
                                - O colaborador só se torna ATIVO na finalização do cadastro.
                                - As etapas intermediárias não publicam eventos.
                                - Finalização, atualização e exclusão publicam os eventos
                                  TRABALHADOR_CRIADO, TRABALHADOR_ATUALIZADO e TRABALHADOR_REMOVIDO.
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