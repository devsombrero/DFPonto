# language: pt
@afastamento
Funcionalidade: msAfastamento - licenças e atestados
  Como analista de RH
  Quero registrar atestados e licenças dos vínculos
  Para que os dias afastados não sejam cobrados na apuração

  Contexto:
    Dado que existe um vínculo ativo

  @smoke @positivo
  Cenário: Registrar um atestado médico
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201
    Então a resposta deve conter um id
    E o campo "status" deve ser "ATIVO"
    E o campo "tipo" deve ser "ATESTADO_MEDICO"
    E o campo "cid" deve ser "J11"
    E o campo "dataFim" deve ser "{{data:hoje-8}}"

  @positivo
  Esquema do Cenário: Registrar afastamento no limite do tipo (<tipo>)
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201 alterando:
      | campo      | valor     |
      | tipo       | <tipo>    |
      | dataInicio | {{data:hoje-200}} |
      | dataFim    | <fim>     |
    Então o campo "tipo" deve ser "<tipo>"

    Exemplos:
      | tipo                | fim               |
      | ATESTADO_MEDICO     | {{data:hoje-186}} |
      | LICENCA_MATERNIDADE | {{data:hoje-81}}  |
      | LICENCA_PATERNIDADE | {{data:hoje-196}} |
      | LICENCA_CASAMENTO   | {{data:hoje-198}} |
      | LICENCA_NOJO        | {{data:hoje-199}} |
      | DOACAO_SANGUE       | {{data:hoje-200}} |
      | AUXILIO_DOENCA      | <remover>         |
      | ACIDENTE_TRABALHO   | <remover>         |
      | SERVICO_MILITAR     | <remover>         |
      | OUTROS              | {{data:hoje-150}} |

  @positivo
  Cenário: Consultar o afastamento por id, por vínculo e na listagem
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201
    E eu guardo o campo "id" como "afastamento"
    E eu enviar um GET para "/api/v1/afastamentos/{{afastamento}}"
    Então o status da resposta deve ser 200
    E o campo "vinculoId" deve ser "{{vinculo}}"
    Quando eu enviar um GET para "/api/v1/afastamentos/vinculo?vinculoId={{vinculo}}"
    Então o status da resposta deve ser 200
    E a lista "id" deve conter "{{afastamento}}"
    Quando eu enviar um GET para "/api/v1/afastamentos?tamanhoPagina=5"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"

  @positivo
  Cenário: Prorrogar e cancelar um afastamento mantendo o histórico
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201
    E eu guardo o campo "id" como "afastamento"
    E eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}" com o corpo:
      """
      {"dataFim":"{{data:hoje-6}}","observacao":"Prorrogado"}
      """
    Então o status da resposta deve ser 200
    E o campo "dataFim" deve ser "{{data:hoje-6}}"
    E o campo "cid" deve ser "J11"
    Quando eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}/cancelamento" com o corpo:
      """
      {"motivo":"Atestado apresentado em duplicidade"}
      """
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "CANCELADO"
    E o campo "motivoCancelamento" deve ser "Atestado apresentado em duplicidade"
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento"
    Então o status da resposta deve ser 201

  @negativo
  Esquema do Cenário: Aplicar as regras do afastamento (<regra>)
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber a mensagem "<mensagem>" alterando:
      | campo      | valor    |
      | tipo       | <tipo>   |
      | dataInicio | <inicio> |
      | dataFim    | <fim>    |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | regra                 | tipo                | inicio            | fim               | mensagem                                                   |
      | atestado acima de 15  | ATESTADO_MEDICO     | {{data:hoje-30}}  | {{data:hoje-15}}  | O afastamento ATESTADO_MEDICO permite no máximo 15 dia(s)   |
      | maternidade acima 120 | LICENCA_MATERNIDADE | {{data:hoje-200}} | {{data:hoje-80}}  | O afastamento LICENCA_MATERNIDADE permite no máximo 120 dia(s) |
      | doação acima de 1     | DOACAO_SANGUE       | {{data:hoje-30}}  | {{data:hoje-29}}  | O afastamento DOACAO_SANGUE permite no máximo 1 dia(s)      |
      | atestado sem fim      | ATESTADO_MEDICO     | {{data:hoje-30}}  | <remover>         | Data de fim é obrigatória para ATESTADO_MEDICO             |
      | fim antes do início   | OUTROS              | {{data:hoje-30}}  | {{data:hoje-31}}  | Data de fim não pode ser anterior à data de início         |

  @negativo
  Cenário: Recusar afastamento sobreposto a outro ativo do vínculo
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201
    E eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" alterando:
      | campo      | valor            |
      | tipo       | OUTROS           |
      | dataInicio | {{data:hoje-9}}  |
      | dataFim    | {{data:hoje-5}}  |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O período informado se sobrepõe a outro afastamento ativo do vínculo"

  @negativo
  Cenário: Não alterar nem cancelar novamente um afastamento cancelado
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201
    E eu guardo o campo "id" como "afastamento"
    E eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}/cancelamento" com o corpo:
      """
      {"motivo":"Lançado por engano"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}/cancelamento" com o corpo:
      """
      {"motivo":"Lançado por engano"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Afastamento já está cancelado"
    Quando eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}" com o corpo:
      """
      {"observacao":"Nova observação"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Afastamento cancelado não pode ser alterado"

  @negativo
  Cenário: Não trocar o vínculo nem cancelar sem motivo
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201
    E eu guardo o campo "id" como "afastamento"
    E eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}" com o corpo:
      """
      {"vinculoId":"outro-vinculo"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O vínculo do afastamento não pode ser alterado"
    Quando eu enviar um PATCH para "/api/v1/afastamentos/{{afastamento}}/cancelamento" com o corpo:
      """
      {}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "motivo: Motivo é obrigatório"

  @negativo
  Cenário: Recusar afastamento de vínculo inexistente
    Dado que o vinculo informado é "inexistente"
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo não encontrado ou inativo: inexistente"

  @negativo
  Esquema do Cenário: Validar os campos do afastamento (<campo>)
    Dado que o vinculo informado é "inexistente"
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" alterando:
      | campo   | valor   |
      | <campo> | <valor> |
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo      | valor       | detalhe                                  |
      | vinculoId  | <remover>   | vinculoId: Vínculo é obrigatório         |
      | tipo       | <remover>   | tipo: Tipo é obrigatório                 |
      | dataInicio | <remover>   | dataInicio: Data de início é obrigatória |
      | cid        | 123         | cid: CID inválido                        |
      | observacao | {{texto:501}} | observacao: Observação deve ter no máximo 500 caracteres |

  @negativo
  Esquema do Cenário: Responder 404 para afastamento inexistente (<operacao>)
    Quando eu enviar um <metodo> para "/api/v1/afastamentos/<caminho>" com o corpo:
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
    Quando eu enviar um GET para "/api/v1/afastamentos/vinculo"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: vinculoId"

  @negativo
  Cenário: Recusar paginação inválida
    Quando eu enviar um GET para "/api/v1/afastamentos?tamanhoPagina=0"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "O tamanho da página deve ser maior que zero e a página não pode ser negativa."
