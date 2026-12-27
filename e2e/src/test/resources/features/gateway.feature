# language: pt
@gateway
Funcionalidade: API Gateway
  Como cliente do DFPonto
  Quero acessar todos os serviços por um único endereço
  Para não depender da porta de cada microsserviço

  @positivo
  Esquema do Cenário: Encaminhar <rota> para o serviço correspondente
    Quando eu enviar um GET para "<rota>/nao-existe"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve conter "<mensagem>"
    E o campo "path" deve ser "<rota>/nao-existe"

    Exemplos:
      | rota                   | mensagem                    |
      | /api/v1/empresas       | Empresa não encontrada      |
      | /api/v1/cargos         | Cargo não encontrado        |
      | /api/v1/departamentos  | Departamento não encontrado |
      | /api/v1/colaboradores  | Colaborador não encontrado  |
      | /api/v1/vinculos       | Vínculo não encontrado      |
      | /api/v1/jornadas       | Jornada não encontrada      |
      | /api/v1/escalas        | Escala não encontrada       |
      | /api/v1/marcacoes      | Marcação não encontrada     |
      | /api/v1/apuracoes      | Apuração não encontrada     |
      | /api/v1/afastamentos   | Afastamento não encontrado  |
      | /api/v1/ferias         | Férias não encontradas      |

  @positivo
  Cenário: Encaminhar o banco de horas para o serviço correspondente
    Quando eu enviar um GET para "/api/v1/banco-horas/lancamentos/nao-existe"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Lançamento não encontrado: nao-existe"

  @positivo
  Cenário: Propagar o identificador de correlação
    Dado que eu envio o cabeçalho "X-Correlation-ID" com o valor "e2e-{{aleatorio>correlacao}}"
    Quando eu enviar um GET para "/api/v1/cargos?tamanhoPagina=1"
    Então o status da resposta deve ser 200
    E o cabeçalho "X-Correlation-ID" da resposta deve ser "e2e-{{correlacao}}"

  @negativo
  Cenário: Recusar rota que não pertence a nenhum serviço
    Quando eu enviar um GET para "/api/v1/inexistente"
    Então o status da resposta deve ser 404
