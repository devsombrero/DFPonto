# language: pt
@escala
Funcionalidade: msEscalaTrabalhador - jornada seguida pelo vínculo
  Como analista de RH
  Quero dizer qual jornada cada vínculo segue a partir de uma data
  Para que a apuração saiba o horário previsto de cada dia

  Contexto:
    Dado que existe um vínculo ativo
    E que existe uma jornada comercial de 40 horas

  @smoke @positivo
  Cenário: Cadastrar a escala de um vínculo com as réplicas do Kafka
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201
    Então a resposta deve conter um id
    E o campo "vinculoId" deve ser "{{vinculo}}"
    E o campo "jornadaId" deve ser "{{jornada}}"
    E o campo "dataInicio" deve ser "{{admissao}}"
    E o campo "dataFim" deve ser nulo

  @positivo
  Cenário: Consultar a escala por id, por vínculo, vigente e na listagem
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201
    E eu guardo o campo "id" como "escala"
    E eu enviar um GET para "/api/v1/escalas/{{escala}}"
    Então o status da resposta deve ser 200
    Quando eu enviar um GET para "/api/v1/escalas/vinculo?vinculoId={{vinculo}}"
    Então o status da resposta deve ser 200
    E a lista "id" deve conter "{{escala}}"
    Quando eu enviar um GET para "/api/v1/escalas/vigente?vinculoId={{vinculo}}&data={{data:hoje-10}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{escala}}"
    Quando eu enviar um GET para "/api/v1/escalas/vigente?vinculoId={{vinculo}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{escala}}"
    Quando eu enviar um GET para "/api/v1/escalas?tamanhoPagina=5"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"

  @positivo
  Cenário: Encerrar a escala e iniciar outra jornada no dia seguinte
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201 alterando:
      | campo   | valor            |
      | dataFim | {{data:hoje-31}} |
    E eu guardo o campo "id" como "primeira"
    Dado que existe uma jornada comercial de 40 horas
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201 alterando:
      | campo      | valor            |
      | dataInicio | {{data:hoje-30}} |
    E eu guardo o campo "id" como "segunda"
    E eu enviar um GET para "/api/v1/escalas/vigente?vinculoId={{vinculo}}&data={{data:hoje-31}}"
    Então o campo "id" deve ser "{{primeira}}"
    Quando eu enviar um GET para "/api/v1/escalas/vigente?vinculoId={{vinculo}}&data={{data:hoje-30}}"
    Então o campo "id" deve ser "{{segunda}}"

  @positivo
  Cenário: Atualizar a data de fim da escala
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201
    E eu guardo o campo "id" como "escala"
    E eu enviar um PATCH para "/api/v1/escalas/{{escala}}" com o corpo:
      """
      {"dataFim":"{{data:hoje+30}}"}
      """
    Então o status da resposta deve ser 200
    E o campo "dataFim" deve ser "{{data:hoje+30}}"
    E o campo "jornadaId" deve ser "{{jornada}}"

  @positivo
  Cenário: Excluir uma escala
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201
    E eu guardo o campo "id" como "escala"
    E eu enviar um DELETE para "/api/v1/escalas/{{escala}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/escalas/{{escala}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Escala não encontrada: {{escala}}"

  @negativo
  Esquema do Cenário: Recusar referência indisponível (<referencia>)
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber a mensagem "<mensagem>" alterando:
      | campo        | valor       |
      | <referencia> | inexistente |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | referencia | mensagem                                     |
      | vinculoId  | Vínculo não encontrado ou inativo: inexistente |
      | jornadaId  | Jornada não encontrada: inexistente            |

  @negativo
  Cenário: Recusar escala de vínculo desligado
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"Fim do contrato"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber a mensagem "Vínculo não encontrado ou inativo"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo não encontrado ou inativo: {{vinculo}}"

  @negativo
  Cenário: Recusar data de fim anterior ao início
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber a mensagem "Data de fim não pode ser anterior" alterando:
      | campo   | valor             |
      | dataFim | {{data:hoje-900}} |
    Então a mensagem de erro deve ser "Data de fim não pode ser anterior à data de início"

  @negativo
  Cenário: Recusar período sobreposto e troca de vínculo
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201
    E eu guardo o campo "id" como "escala"
    E eu enviar um POST para "/api/v1/escalas" com o payload "escala" alterando:
      | campo      | valor            |
      | dataInicio | {{data:hoje-5}}  |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O período informado se sobrepõe a outra escala do vínculo"
    Quando eu enviar um PATCH para "/api/v1/escalas/{{escala}}" com o corpo:
      """
      {"vinculoId":"outro-vinculo"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O vínculo da escala não pode ser alterado"

  @negativo
  Cenário: Informar que não há escala vigente
    Quando eu enviar um GET para "/api/v1/escalas/vigente?vinculoId={{vinculo}}&data={{data:hoje}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve conter "Nenhuma escala vigente para o vínculo {{vinculo}}"

  @negativo
  Esquema do Cenário: Validar os campos da escala (<campo>)
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" alterando:
      | campo   | valor     |
      | <campo> | <remover> |
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo      | detalhe                                 |
      | vinculoId  | vinculoId: Vínculo é obrigatório        |
      | jornadaId  | jornadaId: Jornada é obrigatória        |
      | dataInicio | dataInicio: Data de início é obrigatória |

  @negativo
  Esquema do Cenário: Exigir o vínculo nas consultas (<consulta>)
    Quando eu enviar um GET para "/api/v1/escalas/<consulta>"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: vinculoId"

    Exemplos:
      | consulta |
      | vinculo  |
      | vigente  |

  @negativo
  Cenário: Recusar data inválida na consulta da escala vigente
    Quando eu enviar um GET para "/api/v1/escalas/vigente?vinculoId={{vinculo}}&data=31-12-2026"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve conter "Valor inválido para o parâmetro 'data'"

  @negativo
  Esquema do Cenário: Responder 404 para escala inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/escalas/inexistente" com o corpo:
      """
      {"dataFim":"{{data:hoje}}"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Escala não encontrada: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | PATCH  |
      | DELETE |
