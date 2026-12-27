# language: pt
@ferias
Funcionalidade: msFerias - programação de férias
  Como analista de RH
  Quero programar as férias dos vínculos seguindo a CLT
  Para que os dias de férias não sejam cobrados na apuração

  Contexto:
    Dado que existe um vínculo ativo

  @smoke @positivo
  Cenário: Programar 30 dias de férias após o período aquisitivo
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201
    Então a resposta deve conter um id
    E o campo "status" deve ser "PROGRAMADA"
    E o campo "dias" deve ser "30"
    E o campo "dataFim" deve ser "{{data:hoje-371}}"
    E o campo "periodoAquisitivoInicio" deve ser "{{admissao}}"

  @positivo
  Cenário: Fracionar as férias em três períodos, um deles com 14 dias
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201 alterando:
      | campo | valor |
      | dias  | 14    |
    E eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo      | valor             |
      | dataInicio | {{data:hoje-380}} |
      | dias       | 10                |
    Então o status da resposta deve ser 201
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo      | valor             |
      | dataInicio | {{data:hoje-360}} |
      | dias       | 6                 |
    Então o status da resposta deve ser 201
    Quando eu enviar um GET para "/api/v1/ferias/vinculo?vinculoId={{vinculo}}"
    Então o status da resposta deve ser 200
    E o campo "" deve ter 3 itens

  @positivo
  Cenário: Programar férias com abono pecuniário de 10 dias
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201 alterando:
      | campo     | valor |
      | dias      | 20    |
      | diasAbono | 10    |
    Então o campo "diasAbono" deve ser "10"

  @positivo
  Cenário: Consultar, alterar e cancelar férias liberando o saldo
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201
    E eu guardo o campo "id" como "ferias"
    E eu enviar um GET para "/api/v1/ferias/{{ferias}}"
    Então o status da resposta deve ser 200
    E o campo "vinculoId" deve ser "{{vinculo}}"
    Quando eu enviar um GET para "/api/v1/ferias?tamanhoPagina=5"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    Quando eu enviar um PATCH para "/api/v1/ferias/{{ferias}}" com o corpo:
      """
      {"dataInicio":"{{data:hoje-390}}","observacao":"Remarcadas"}
      """
    Então o status da resposta deve ser 200
    E o campo "dataInicio" deve ser "{{data:hoje-390}}"
    E o campo "dias" deve ser "30"
    Quando eu enviar um PATCH para "/api/v1/ferias/{{ferias}}/cancelamento" com o corpo:
      """
      {"motivo":"Colaborador pediu remarcação"}
      """
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "CANCELADA"
    E o campo "motivoCancelamento" deve ser "Colaborador pediu remarcação"
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias"
    Então o status da resposta deve ser 201

  @negativo
  Esquema do Cenário: Aplicar as regras de um único período (<regra>)
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber a mensagem "<mensagem>" alterando:
      | campo                   | valor        |
      | periodoAquisitivoInicio | <aquisitivo> |
      | dataInicio              | <inicio>     |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve conter "<mensagem>"

    Exemplos:
      | regra                       | aquisitivo        | inicio            | mensagem                                                     |
      | aquisitivo não completado   | {{admissao}}      | {{data:hoje-500}} | As férias só podem começar após o fim do período aquisitivo |

  @negativo
  Esquema do Cenário: Aplicar as regras do período aquisitivo (<regra>)
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201 alterando:
      | campo     | valor        |
      | dias      | <dias1>      |
      | diasAbono | <abono1>     |
    E eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo      | valor        |
      | dataInicio | <inicio2>    |
      | dias       | <dias2>      |
      | diasAbono  | <abono2>     |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | regra                    | dias1 | abono1 | inicio2           | dias2 | abono2 | mensagem                                                              |
      | mais de 30 dias          | 20    | 0      | {{data:hoje-370}} | 15    | 0      | As férias do período aquisitivo passam de 30 dias, contando o abono: 35 |
      | sem período de 14 dias   | 10    | 0      | {{data:hoje-370}} | 10    | 0      | Um dos períodos de férias deve ter pelo menos 14 dias                 |
      | abono acima de 10        | 14    | 6      | {{data:hoje-370}} | 5     | 5      | O abono pecuniário do período aquisitivo passa de 10 dias             |
      | sobreposição             | 14    | 0      | {{data:hoje-395}} | 5     | 0      | O período informado se sobrepõe a outras férias programadas do vínculo |

  @negativo
  Cenário: Limitar o período aquisitivo a três períodos de férias
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201 alterando:
      | campo | valor |
      | dias  | 14    |
    E eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo      | valor             |
      | dataInicio | {{data:hoje-380}} |
      | dias       | 5                 |
    E eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo      | valor             |
      | dataInicio | {{data:hoje-370}} |
      | dias       | 5                 |
    E eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo      | valor             |
      | dataInicio | {{data:hoje-360}} |
      | dias       | 5                 |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O período aquisitivo permite no máximo 3 períodos de férias"

  @negativo
  Cenário: Recusar período aquisitivo sobreposto a outro do vínculo
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201 alterando:
      | campo | valor |
      | dias  | 14    |
    E eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo                   | valor             |
      | periodoAquisitivoInicio | {{data:hoje-799}} |
      | dataInicio              | {{data:hoje-300}} |
      | dias                    | 14                |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O período aquisitivo informado se sobrepõe a outro período aquisitivo do vínculo"

  @negativo
  Cenário: Não alterar nem cancelar novamente férias canceladas
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201
    E eu guardo o campo "id" como "ferias"
    E eu enviar um PATCH para "/api/v1/ferias/{{ferias}}" com o corpo:
      """
      {"vinculoId":"outro-vinculo"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O vínculo das férias não pode ser alterado"
    Quando eu enviar um PATCH para "/api/v1/ferias/{{ferias}}/cancelamento" com o corpo:
      """
      {}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "motivo: Motivo é obrigatório"
    Quando eu enviar um PATCH para "/api/v1/ferias/{{ferias}}/cancelamento" com o corpo:
      """
      {"motivo":"Programadas por engano"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um PATCH para "/api/v1/ferias/{{ferias}}/cancelamento" com o corpo:
      """
      {"motivo":"Programadas por engano"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Férias já estão canceladas"
    Quando eu enviar um PATCH para "/api/v1/ferias/{{ferias}}" com o corpo:
      """
      {"observacao":"Nova observação"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Férias canceladas não podem ser alteradas"

  @negativo
  Cenário: Recusar férias de vínculo inexistente
    Dado que o vinculo informado é "inexistente"
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo não encontrado ou inativo: inexistente"

  @negativo
  Esquema do Cenário: Validar os campos das férias (<campo> = <valor>)
    Dado que o vinculo informado é "inexistente"
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" alterando:
      | campo   | valor   |
      | <campo> | <valor> |
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo                   | valor         | detalhe                                                             |
      | vinculoId               | <remover>     | vinculoId: Vínculo é obrigatório                                    |
      | periodoAquisitivoInicio | <remover>     | periodoAquisitivoInicio: Início do período aquisitivo é obrigatório |
      | dataInicio              | <remover>     | dataInicio: Data de início é obrigatória                            |
      | dias                    | <remover>     | dias: Dias é obrigatório                                            |
      | dias                    | 4             | dias: Férias devem ter pelo menos 5 dias                            |
      | dias                    | 31            | dias: Férias devem ter no máximo 30 dias                            |
      | diasAbono               | -1            | diasAbono: Abono não pode ser negativo                              |
      | diasAbono               | 11            | diasAbono: Abono deve ter no máximo 10 dias                         |
      | observacao              | {{texto:501}} | observacao: Observação deve ter no máximo 500 caracteres            |

  @negativo
  Esquema do Cenário: Responder 404 para férias inexistentes (<operacao>)
    Quando eu enviar um <metodo> para "/api/v1/ferias/<caminho>" com o corpo:
      """
      {"motivo":"Teste","observacao":"Teste"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve conter "inexistente"

    Exemplos:
      | operacao     | metodo | caminho                  |
      | consulta     | GET    | inexistente              |
      | alteração    | PATCH  | inexistente              |
      | cancelamento | PATCH  | inexistente/cancelamento |

  @negativo
  Cenário: Exigir o vínculo na consulta por vínculo
    Quando eu enviar um GET para "/api/v1/ferias/vinculo"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: vinculoId"

  @negativo
  Cenário: Recusar paginação inválida
    Quando eu enviar um GET para "/api/v1/ferias?tamanhoPagina=0"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
