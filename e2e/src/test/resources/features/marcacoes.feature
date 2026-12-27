# language: pt
@marcacao
Funcionalidade: msMarcacaoPonto - batidas de ponto
  Como colaborador
  Quero registrar minhas batidas
  Para que o ponto seja apurado conforme a Portaria 671

  Contexto:
    Dado que existe um vínculo ativo

  @smoke @positivo
  Cenário: Registrar batidas com NSR sequencial por vínculo
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber o status 201
    Então a resposta deve conter um id
    E o campo "nsr" deve ser "1"
    E o campo "status" deve ser "VALIDA"
    E o campo "origem" deve ser "REP"
    E o campo "dataHora" deve ser "{{data:hoje-1}}T08:00:00"
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" alterando:
      | campo    | valor                     |
      | dataHora | {{data:hoje-1}}T12:00:00 |
      | origem   | MOBILE                    |
    Então o status da resposta deve ser 201
    E o campo "nsr" deve ser "2"

  @positivo
  Cenário: Consultar a marcação por id e por vínculo e período
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber o status 201
    E eu guardo o campo "id" como "marcacao"
    E eu enviar um GET para "/api/v1/marcacoes/{{marcacao}}"
    Então o status da resposta deve ser 200
    E o campo "vinculoId" deve ser "{{vinculo}}"
    Quando eu enviar um GET para "/api/v1/marcacoes?vinculoId={{vinculo}}&dataInicio={{data:hoje-1}}&dataFim={{data:hoje}}"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E a lista "conteudo.id" deve conter "{{marcacao}}"
    Quando eu enviar um GET para "/api/v1/marcacoes?vinculoId={{vinculo}}&dataInicio={{data:hoje}}&dataFim={{data:hoje}}"
    Então a lista "conteudo.id" não deve conter "{{marcacao}}"

  @positivo
  Cenário: Corrigir uma batida errada desconsiderando e registrando um ajuste
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber o status 201
    E eu guardo o campo "id" como "marcacao"
    E eu enviar um PATCH para "/api/v1/marcacoes/{{marcacao}}/desconsideracao" com o corpo:
      """
      {"justificativa":"Batida registrada por engano"}
      """
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "DESCONSIDERADA"
    E o campo "motivoDesconsideracao" deve ser "Batida registrada por engano"
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" alterando:
      | campo         | valor                     |
      | origem        | AJUSTE                    |
      | justificativa | Esqueceu de bater o ponto |
    Então o status da resposta deve ser 201
    E o campo "origem" deve ser "AJUSTE"
    E o campo "status" deve ser "VALIDA"
    E o campo "justificativa" deve ser "Esqueceu de bater o ponto"

  @negativo
  Cenário: Recusar vínculo inexistente
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" alterando:
      | campo     | valor       |
      | vinculoId | inexistente |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo não encontrado ou inativo: inexistente"

  @negativo
  Cenário: Recusar batida de vínculo desligado
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"Fim do contrato"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber a mensagem "Vínculo não encontrado ou inativo"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo não encontrado ou inativo: {{vinculo}}"

  @negativo
  Esquema do Cenário: Aplicar as regras da batida (<regra>)
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber a mensagem "<mensagem>" alterando:
      | campo    | valor     |
      | dataHora | <quando>  |
      | origem   | <origem>  |
    Então a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | regra                 | quando                      | origem | mensagem                                                |
      | batida no futuro      | {{data:hoje+1}}T08:00:00    | REP    | A marcação não pode estar no futuro                     |
      | antes da admissão     | {{data:hoje-900}}T08:00:00  | REP    | A marcação não pode ser anterior à admissão do vínculo  |
      | ajuste sem justificativa | {{data:hoje-1}}T09:00:00 | AJUSTE | Marcação de AJUSTE exige justificativa                  |

  @negativo
  Cenário: Recusar duas batidas válidas no mesmo minuto
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber o status 201
    E eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" alterando:
      | campo    | valor                    |
      | dataHora | {{data:hoje-1}}T08:00:30 |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Já existe uma marcação válida neste minuto para o vínculo"

  @negativo
  Cenário: Não desconsiderar duas vezes nem sem justificativa
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber o status 201
    E eu guardo o campo "id" como "marcacao"
    E eu enviar um PATCH para "/api/v1/marcacoes/{{marcacao}}/desconsideracao" com o corpo:
      """
      {}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "justificativa: Justificativa é obrigatória"
    Quando eu enviar um PATCH para "/api/v1/marcacoes/{{marcacao}}/desconsideracao" com o corpo:
      """
      {"justificativa":"Engano"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um PATCH para "/api/v1/marcacoes/{{marcacao}}/desconsideracao" com o corpo:
      """
      {"justificativa":"Engano"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "A marcação já foi desconsiderada"

  @negativo
  Esquema do Cenário: Validar os campos da marcação (<campo>)
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" alterando:
      | campo   | valor   |
      | <campo> | <valor> |
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo         | valor         | detalhe                                                    |
      | vinculoId     | <remover>     | vinculoId: Vínculo é obrigatório                           |
      | dataHora      | <remover>     | dataHora: Data e hora são obrigatórias                     |
      | origem        | <remover>     | origem: Origem é obrigatória                               |
      | justificativa | {{texto:501}} | justificativa: Justificativa deve ter no máximo 500 caracteres |

  @negativo
  Cenário: Recusar origem desconhecida
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" alterando:
      | campo  | valor   |
      | origem | RELOGIO |
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Corpo da requisição ausente ou malformado"

  @negativo
  Cenário: Exigir o vínculo na consulta de marcações
    Quando eu enviar um GET para "/api/v1/marcacoes"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: vinculoId"

  @negativo
  Cenário: Recusar período invertido na consulta
    Quando eu enviar um GET para "/api/v1/marcacoes?vinculoId={{vinculo}}&dataInicio={{data:hoje}}&dataFim={{data:hoje-1}}"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Data de fim não pode ser anterior à data de início"

  @negativo
  Cenário: Recusar paginação inválida na consulta
    Quando eu enviar um GET para "/api/v1/marcacoes?vinculoId={{vinculo}}&tamanhoPagina=0"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetros de paginação inválidos"

  @negativo
  Esquema do Cenário: Responder 404 para marcação inexistente (<metodo>)
    Quando eu enviar um <metodo> para "/api/v1/marcacoes/inexistente<sufixo>" com o corpo:
      """
      {"justificativa":"X"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Marcação não encontrada: inexistente"

    Exemplos:
      | metodo | sufixo            |
      | GET    |                   |
      | PATCH  | /desconsideracao  |
