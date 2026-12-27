package br.com.devsombrero.dfponto.srv.afastamento.config;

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
                        .title("DFPonto - msAfastamento API")
                        .description("""
                                # msAfastamento - Licenças e atestados

                                Serviço do DFPonto que registra licenças, atestados e demais afastamentos
                                de cada vínculo. Cada alteração é publicada no tópico Kafka `afastamento.eventos`,
                                consumido pela apuração diária.

                                ## Funcionalidades
                                - Registro de afastamentos (vínculo, tipo, período, CID e observação).
                                - Consulta por ID, por vínculo e paginada.
                                - Atualização parcial e cancelamento com motivo.

                                ## Regras de negócio
                                - O vínculo deve existir e estar ATIVO. Esse dado chega pelo tópico `vinculo.eventos`.
                                - A data de fim não pode ser anterior à data de início. Ela só é opcional para
                                  AUXILIO_DOENCA, ACIDENTE_TRABALHO e SERVICO_MILITAR.
                                - Limites por tipo: ATESTADO_MEDICO 15 dias (depois disso o afastamento é pelo INSS),
                                  LICENCA_MATERNIDADE 120, LICENCA_PATERNIDADE 5, LICENCA_CASAMENTO 3,
                                  LICENCA_NOJO 2 e DOACAO_SANGUE 1.
                                - Afastamentos ativos de um mesmo vínculo não podem se sobrepor.
                                - O vínculo não pode ser alterado, e um afastamento cancelado não pode ser alterado.
                                - Eventos publicados: AFASTAMENTO_REGISTRADO, AFASTAMENTO_ATUALIZADO e AFASTAMENTO_CANCELADO.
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