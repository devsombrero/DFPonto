package br.com.devsombrero.dfponto.srv.vinculo.config;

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
                        .title("DFPonto - msVinculoTrabalhador API")
                        .description("""
                                # msVinculoTrabalhador - Contrato CLT

                                Serviço do DFPonto responsável pelos vínculos empregatícios: qual trabalhador
                                está contratado por qual empresa, em qual cargo e departamento.
                                Cada alteração é publicada no tópico Kafka `vinculo.eventos`.

                                ## Funcionalidades

                                - Cadastro de vínculos.
                                - Consulta por ID, por trabalhador e paginada.
                                - Atualização parcial e afastamento (status AFASTADO).
                                - Desligamento com data e motivo.
                                - Exclusão de vínculos.

                                ## Regras de negócio

                                - Trabalhador, empresa, cargo e departamento devem existir e estar ativos.
                                  Esses dados chegam pelos tópicos `trabalhador.eventos`, `empresa.eventos`,
                                  `cargo.eventos` e `departamento.eventos`.
                                - Matrícula única por empresa.
                                - Um trabalhador não pode ter dois vínculos ATIVO na mesma empresa.
                                - Contratos DETERMINADO (até 2 anos) e EXPERIENCIA (até 90 dias) exigem data de fim prevista.
                                - Salário maior que zero e carga horária semanal de até 44 horas.
                                - Vínculo desligado não pode ser alterado.
                                - Eventos publicados: VINCULO_CRIADO, VINCULO_ATUALIZADO,
                                  VINCULO_DESLIGADO e VINCULO_REMOVIDO.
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