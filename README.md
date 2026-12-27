# DFPonto

Sistema de controle de ponto eletrônico dividido em microsserviços. Cada serviço cuida de um único contexto do domínio, tem o seu próprio banco MongoDB e conversa com os demais por eventos no Apache Kafka. Todas as requisições externas entram pelo API Gateway.

## Serviços

| Serviço | Pasta | Porta | Rota no gateway |
|---|---|---|---|
| Gateway | `dfponto-gateway` | 8080 | - |
| msTrabalhador | `dfponto-srv-trabalhador` | 8081 | `/api/v1/colaboradores` |
| msVinculoTrabalhador | `dfponto-srv-vinculo-trabalhador` | 8082 | `/api/v1/vinculos` |
| msCargo | `dfponto-srv-cargo` | 8083 | `/api/v1/cargos` |
| msDepartamento | `dfponto-srv-departamento` | 8084 | `/api/v1/departamentos` |
| msJornada | `dfponto-srv-jornada` | 8085 | `/api/v1/jornadas` |
| msEscalaTrabalhador | `dfponto-srv-escala-trabalhador` | 8086 | `/api/v1/escalas` |
| msMarcacaoPonto | `dfponto-srv-marcacao-ponto` | 8087 | `/api/v1/marcacoes` |
| msApuracaoDiaria | `dfponto-srv-apuracao-diaria` | 8088 | `/api/v1/apuracoes` |
| msBancoHoras | `dfponto-srv-banco-horas` | 8089 | `/api/v1/banco-horas` |
| msAfastamento | `dfponto-srv-afastamento` | 8090 | `/api/v1/afastamentos` |
| msFerias | `dfponto-srv-ferias` | 8091 | `/api/v1/ferias` |
| msEmpresa | `dfponto-srv-empresa` | 8092 | `/api/v1/empresas` |

O gateway encaminha `http://localhost:8080/api/v1/<recurso>/**` para o serviço correspondente. O endereço de cada serviço pode ser trocado pela variável de ambiente `<SERVICO>_URL`, por exemplo `EMPRESA_URL` ou `BANCO_HORAS_URL`.

## Eventos

Cada serviço publica as mudanças do seu agregado em um tópico próprio e guarda, no seu banco, uma cópia local dos dados de outros serviços que precisa consultar. Não há chamadas REST entre serviços.

| Tópico | Produtor | Consumidores |
|---|---|---|
| `empresa.eventos` | msEmpresa | msVinculoTrabalhador |
| `trabalhador.eventos` | msTrabalhador | msVinculoTrabalhador |
| `cargo.eventos` | msCargo | msVinculoTrabalhador |
| `departamento.eventos` | msDepartamento | msVinculoTrabalhador |
| `vinculo.eventos` | msVinculoTrabalhador | msEscalaTrabalhador, msMarcacaoPonto, msApuracaoDiaria, msBancoHoras, msAfastamento, msFerias |
| `jornada.eventos` | msJornada | msEscalaTrabalhador, msApuracaoDiaria |
| `escala.eventos` | msEscalaTrabalhador | msApuracaoDiaria |
| `marcacao.eventos` | msMarcacaoPonto | msApuracaoDiaria |
| `afastamento.eventos` | msAfastamento | msApuracaoDiaria |
| `ferias.eventos` | msFerias | msApuracaoDiaria |
| `apuracao.eventos` | msApuracaoDiaria | msBancoHoras |
| `banco-horas.eventos` | msBancoHoras | - |

Todas as mensagens usam o mesmo envelope em JSON. A chave da mensagem é o `id` do agregado.

```json
{
  "tipo": "EMPRESA_CRIADA",
  "id": "6650f1c2e9b1e8a3d4c5b6a7",
  "ocorridoEm": "2026-12-13T10:15:30",
  "dados": {}
}
```

`tipo` segue o padrão `<AGREGADO>_<EVENTO>` (por exemplo `EMPRESA_CRIADA`, `EMPRESA_ATUALIZADA`, `EMPRESA_REMOVIDA`) e `dados` traz o estado atual do agregado.

## Como executar

Subir MongoDB e Kafka e criar os tópicos:

```bash
docker compose up -d
```

Subir o gateway e os serviços desejados, cada um na sua pasta:

```bash
cd dfponto-gateway
./mvnw spring-boot:run
```

## Client

A interface web fica em `dfponto-client`: um shell em Angular com Angular Material que carrega quatro microfrontends (Cadastros, Jornadas, Ponto e Ausências) com Native Federation. Veja o README da pasta para executar.

## Testes de API

A pasta `e2e` tem os cenários em Cucumber com REST Assured, todos chamados pelo gateway. Com o MongoDB, o Kafka, os 12 serviços e o gateway no ar:

```bash
cd e2e
mvn test                                         # todos os cenários
mvn test -Dcucumber.filter.tags="@ferias"        # só um serviço
mvn test -Dcucumber.filter.tags="@integrado"     # fluxo entre todos os serviços
```

Tags por serviço: `@gateway`, `@empresa`, `@cargo`, `@departamento`, `@trabalhador`, `@vinculo`, `@jornada`, `@escala`, `@marcacao`, `@apuracao`, `@banco-horas`, `@afastamento` e `@ferias`.

O workflow `Testes de API` roda cada tag num job separado do GitHub Actions, com o ambiente completo, e publica o relatório do Cucumber e os logs dos serviços.
