# language: pt
@banco-horas
Funcionalidade: msBancoHoras - extrato do banco de horas
  Como analista de ponto
  Quero acompanhar créditos, débitos e ajustes do banco de horas
  Para saber o saldo de horas de cada vínculo

  @smoke @positivo
  Cenário: Registrar ajuste, compensação e pagamento e conferir o extrato
    Dado que existe um vínculo ativo
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento" até receber o status 201
    Então o campo "origem" deve ser "MANUAL"
    E o campo "tipo" deve ser "AJUSTE"
    E o campo "minutos" deve ser "600"
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento" alterando:
      | campo   | valor       |
      | tipo    | COMPENSACAO |
      | minutos | 120         |
    Então o status da resposta deve ser 201
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento" alterando:
      | campo   | valor     |
      | tipo    | PAGAMENTO |
      | minutos | 60        |
    Então o status da resposta deve ser 201
    Quando eu enviar um GET para "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}"
    Então o status da resposta deve ser 200
    E o campo "saldoMinutos" deve ser "420"
    Quando eu enviar um GET para "/api/v1/banco-horas/extrato?vinculoId={{vinculo}}&dataInicio={{data:hoje-7}}&dataFim={{data:hoje}}"
    Então o status da resposta deve ser 200
    E o campo "saldoAnterior" deve ser "0"
    E o campo "lancamentos" deve ter 3 itens
    E o campo "lancamentos[0].saldoAcumulado" deve ser "600"
    E o campo "saldoFinal" deve ser "420"

  @positivo
  Cenário: Consultar e remover um lançamento manual
    Dado que existe um vínculo ativo
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento" até receber o status 201
    E eu guardo o campo "id" como "lancamento"
    E eu enviar um GET para "/api/v1/banco-horas/lancamentos/{{lancamento}}"
    Então o status da resposta deve ser 200
    E o campo "vinculoId" deve ser "{{vinculo}}"
    Quando eu enviar um DELETE para "/api/v1/banco-horas/lancamentos/{{lancamento}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}"
    Então o campo "saldoMinutos" deve ser "0"
    Quando eu enviar um GET para "/api/v1/banco-horas/lancamentos/{{lancamento}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Lançamento não encontrado: {{lancamento}}"

  @positivo
  Cenário: Lançar automaticamente o saldo da apuração e substituí-lo no recálculo
    # A escala de um único dia faz a apuração calcular só a falta desse dia
    Dado que existe um vínculo ativo
    E que existe uma jornada comercial de 40 horas
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201 alterando:
      | campo      | valor              |
      | dataInicio | {{data:semana-2}}  |
      | dataFim    | {{data:semana-2}}  |
    E eu consultar "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}" até o campo "saldoMinutos" ser "-480"
    E eu enviar um GET para "/api/v1/banco-horas/extrato?vinculoId={{vinculo}}&dataInicio={{data:semana-2}}&dataFim={{data:semana-2}}"
    Então o campo "lancamentos" deve ter 1 itens
    E o campo "lancamentos[0].lancamento.origem" deve ser "AUTOMATICA"
    E o campo "lancamentos[0].lancamento.tipo" deve ser "DEBITO"
    E o campo "lancamentos[0].saldoAcumulado" deve ser "-480"
    E eu guardo o campo "lancamentos[0].lancamento.id" como "automatico"
    Quando eu enviar um DELETE para "/api/v1/banco-horas/lancamentos/{{automatico}}"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Lançamentos automáticos só mudam pelo reprocessamento da apuração"
    Dado que o colaborador bateu o ponto em "{{data:semana-2}}" às "08:00, 12:00, 13:00, 18:00"
    Quando eu consultar "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}" até o campo "saldoMinutos" ser "60"
    E eu enviar um GET para "/api/v1/banco-horas/extrato?vinculoId={{vinculo}}&dataInicio={{data:semana-2}}&dataFim={{data:semana-2}}"
    Então o campo "lancamentos" deve ter 1 itens
    E o campo "lancamentos[0].lancamento.tipo" deve ser "CREDITO"

  @negativo
  Esquema do Cenário: Aplicar as regras do lançamento manual (<regra>)
    Dado que existe um vínculo ativo
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento" até receber a mensagem "<mensagem>" alterando:
      | campo   | valor     |
      | tipo    | <tipo>    |
      | minutos | <minutos> |
      | data    | <data>    |
    Então o status da resposta deve ser <status>
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | regra                 | tipo        | minutos | data            | status | mensagem                                                     |
      | tipo automático       | CREDITO     | 60      | {{data:hoje-1}} | 422    | Lançamentos manuais devem ser AJUSTE, COMPENSACAO ou PAGAMENTO |
      | ajuste zerado         | AJUSTE      | 0       | {{data:hoje-1}} | 400    | Minutos do ajuste não podem ser zero                         |
      | compensação negativa  | COMPENSACAO | -10     | {{data:hoje-1}} | 400    | Minutos de COMPENSACAO devem ser positivos                   |
      | saldo insuficiente    | PAGAMENTO   | 60      | {{data:hoje-1}} | 422    | Saldo insuficiente: 0 minutos disponíveis                    |
      | data futura           | AJUSTE      | 60      | {{data:hoje+1}} | 422    | A data do lançamento não pode ser futura                     |

  @negativo
  Cenário: Recusar lançamento de vínculo inexistente
    Dado que o vinculo informado é "inexistente"
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo não encontrado ou inativo: inexistente"

  @negativo
  Esquema do Cenário: Validar os campos do lançamento (<campo>)
    Dado que o vinculo informado é "inexistente"
    Quando eu enviar um POST para "/api/v1/banco-horas/lancamentos" com o payload "lancamento" alterando:
      | campo   | valor     |
      | <campo> | <remover> |
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo         | detalhe                                    |
      | data          | data: Data é obrigatória                   |
      | tipo          | tipo: Tipo é obrigatório                   |
      | minutos       | minutos: Minutos são obrigatórios          |
      | justificativa | justificativa: Justificativa é obrigatória |

  @negativo
  Cenário: Recusar extrato com período invertido
    Quando eu enviar um GET para "/api/v1/banco-horas/extrato?vinculoId=qualquer&dataInicio={{data:hoje}}&dataFim={{data:hoje-1}}"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Data de fim não pode ser anterior à data de início"

  @negativo
  Esquema do Cenário: Exigir o vínculo nas consultas (<consulta>)
    Quando eu enviar um GET para "/api/v1/banco-horas/<consulta>"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: vinculoId"

    Exemplos:
      | consulta                                                  |
      | saldo                                                     |
      | extrato?dataInicio={{data:hoje-1}}&dataFim={{data:hoje}}  |

  @negativo
  Esquema do Cenário: Responder 404 para lançamento inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/banco-horas/lancamentos/inexistente"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Lançamento não encontrado: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | DELETE |
