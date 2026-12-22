package br.com.devsombrero.dfponto.srv.marcacao.config;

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
                        .title("DFPonto - msMarcacaoPonto API")
                        .description("""
                                # msMarcacaoPonto - Batidas

                                Serviço do DFPonto que registra as marcações de ponto de cada vínculo.
                                Cada registro e desconsideração é publicado no tópico Kafka `marcacao.eventos`.

                                ## Funcionalidades

                                - Registro de marcação com origem REP, WEB, MOBILE ou AJUSTE e NSR sequencial por vínculo.
                                - Consulta por ID e por vínculo em um período, paginada e em ordem de data e hora.
                                - Desconsideração de marcação com justificativa.

                                ## Regras de negócio

                                - O vínculo deve existir e estar ATIVO. Esses dados chegam pelo tópico `vinculo.eventos`.
                                - A marcação não pode ser anterior à admissão nem estar no futuro (tolerância de 1 minuto).
                                - Os segundos são descartados, e um vínculo não pode ter duas marcações válidas no mesmo minuto.
                                - Marcações de AJUSTE exigem justificativa.
                                - Marcações não são alteradas nem excluídas: são desconsideradas e complementadas por AJUSTE.
                                - Eventos publicados: MARCACAO_REGISTRADA e MARCACAO_DESCONSIDERADA.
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