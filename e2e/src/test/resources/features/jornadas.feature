# language: pt
@jornada
Funcionalidade: msJornada - jornada padrão semanal
  Como analista de RH
  Quero cadastrar as jornadas padrão da empresa
  Para que as escalas e a apuração saibam o horário previsto

  @smoke @positivo
  Cenário: Cadastrar uma jornada comercial de 40 horas
    Quando eu enviar um POST para "/api/v1/jornadas" com o payload "jornada"
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E o campo "cargaSemanalMinutos" deve ser "2400"
    E o campo "dias" deve ter 7 itens
    E o campo "dias[0].cargaDiariaMinutos" deve ser "480"
    E o campo "dias[0].entrada" deve ser "08:00"
    E o campo "dias[5].folga" deve ser "true"
    E o campo "toleranciaMinutos" deve ser "10"

  @positivo
  Cenário: Cadastrar uma jornada de 44 horas com meio período no sábado
    Quando eu enviar um POST para "/api/v1/jornadas" com o payload "jornada" alterando:
      | campo  | valor                                                                     |
      | dias.5 | {"diaSemana":"SATURDAY","folga":false,"entrada":"08:00","saida":"12:00"} |
    Então o status da resposta deve ser 201
    E o campo "cargaSemanalMinutos" deve ser "2640"

  @positivo
  Cenário: Consultar a jornada por id, por descrição e na listagem
    Dado que existe uma jornada comercial de 40 horas
    Quando eu enviar um GET para "/api/v1/jornadas/{{jornada}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{jornada}}"
    Quando eu enviar um GET para "/api/v1/jornadas/descricao?descricao=Comercial 40h E2E {{descricaoJornada}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{jornada}}"
    Quando eu enviar um GET para "/api/v1/jornadas?tamanhoPagina=5"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"

  @positivo
  Cenário: Atualizar a tolerância e a semana da jornada
    Dado que existe uma jornada comercial de 40 horas
    E eu guardo o campo "descricao" como "descricaoOriginal"
    Quando eu enviar um PATCH para "/api/v1/jornadas/{{jornada}}" com o payload "jornada" alterando:
      | campo              | valor     |
      | descricao          | <remover> |
      | toleranciaMinutos  | 5         |
      | dias.4.saida       | 16:00     |
    Então o status da resposta deve ser 200
    E o campo "toleranciaMinutos" deve ser "5"
    E o campo "dias[4].cargaDiariaMinutos" deve ser "420"
    E o campo "cargaSemanalMinutos" deve ser "2340"
    E o campo "descricao" deve ser "{{descricaoOriginal}}"

  @positivo
  Cenário: Excluir uma jornada
    Dado que existe uma jornada comercial de 40 horas
    Quando eu enviar um DELETE para "/api/v1/jornadas/{{jornada}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/jornadas/{{jornada}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Jornada não encontrada: {{jornada}}"

  @negativo
  Esquema do Cenário: Aplicar as regras da CLT na jornada (<regra>)
    Quando eu enviar um POST para "/api/v1/jornadas" com o payload "jornada" alterando:
      | campo    | valor    |
      | <campo1> | <valor1> |
      | <campo2> | <valor2> |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | regra                   | campo1                | valor1                                                                                                     | campo2                  | valor2                                                                         | mensagem                                                          |
      | sem folga (DSR)         | dias.5                | {"diaSemana":"SATURDAY","folga":false,"entrada":"08:00","saida":"09:00"}                                   | dias.6                  | {"diaSemana":"SUNDAY","folga":false,"entrada":"08:00","saida":"09:00"}         | A jornada deve ter ao menos um dia de folga (DSR)                 |
      | acima de 44h semanais   | dias.5                | {"diaSemana":"SATURDAY","folga":false,"entrada":"08:00","saidaIntervalo":"10:00","retornoIntervalo":"10:15","saida":"13:00"} | descricao | Jornada 44h45 {{aleatorio}} | A carga semanal não pode passar de 44 horas (2640 minutos)        |
      | acima de 8h diárias     | dias.0.saida          | 18:00                                                                                                      | descricao               | Jornada 9h {{aleatorio}}                                                       | A jornada diária não pode passar de 8 horas: MONDAY                |
      | intervalo curto acima 6h | dias.0.retornoIntervalo | 12:30                                                                                                    | dias.0.saida            | 16:30                                                                          | Jornada acima de 6 horas exige intervalo entre 1 e 2 horas: MONDAY |
      | sem intervalo acima 4h  | dias.0                | {"diaSemana":"MONDAY","folga":false,"entrada":"08:00","saida":"12:30"}                                     | descricao               | Jornada {{aleatorio}}                                                          | Jornada acima de 4 horas exige intervalo de ao menos 15 minutos: MONDAY |
      | intervalo incompleto    | dias.0.retornoIntervalo | <remover>                                                                                                | descricao               | Jornada {{aleatorio}}                                                          | Saída e retorno do intervalo devem ser informados juntos: MONDAY   |
      | horários fora de ordem  | dias.0.saida          | 07:00                                                                                                      | descricao               | Jornada {{aleatorio}}                                                          | Os horários devem estar em ordem crescente, sem virar o dia: MONDAY |
      | horário com segundos    | dias.0.saidaIntervalo | 12:00:30                                                                                                   | descricao               | Jornada {{aleatorio}}                                                          | Os horários devem ser informados em horas e minutos, sem segundos: MONDAY |
      | folga com horário       | dias.6.entrada        | 08:00                                                                                                      | dias.6.saida            | 09:00                                                                          | Dia de folga não pode ter horários: SUNDAY |
      | dia útil sem entrada    | dias.0.entrada        | <remover>                                                                                                  | descricao               | Jornada {{aleatorio}}                                                          | Entrada e saída são obrigatórias em dia de trabalho: MONDAY        |
      | dia da semana repetido  | dias.1.diaSemana      | MONDAY                                                                                                     | descricao               | Jornada {{aleatorio}}                                                          | Dia da semana repetido: MONDAY                                    |

  @negativo
  Esquema do Cenário: Validar os campos da jornada (<caso>)
    Quando eu enviar um POST para "/api/v1/jornadas" com o payload "jornada" alterando:
      | campo   | valor   |
      | <campo> | <valor> |
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Erro de validação dos campos da requisição"
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | caso                | campo             | valor         | detalhe                                                  |
      | sem descrição       | descricao         | <remover>     | descricao: Descrição é obrigatória                       |
      | descrição longa     | descricao         | {{texto:101}} | descricao: Descrição deve ter no máximo 100 caracteres   |
      | sem tolerância      | toleranciaMinutos | <remover>     | toleranciaMinutos: Tolerância é obrigatória              |
      | tolerância negativa | toleranciaMinutos | -1            | toleranciaMinutos: Tolerância não pode ser negativa      |
      | tolerância alta     | toleranciaMinutos | 11            | toleranciaMinutos: Tolerância não pode passar de 10 minutos |
      | seis dias           | dias.6            | <remover>     | dias: Informe os 7 dias da semana                        |
      | dia sem nome        | dias.0.diaSemana  | <remover>     | dias[0].diaSemana: Dia da semana é obrigatório           |

  @negativo
  Cenário: Não permitir descrição de jornada repetida
    Dado que existe uma jornada comercial de 40 horas
    E eu guardo o campo "descricao" como "descricaoUsada"
    Quando eu enviar um POST para "/api/v1/jornadas" com o payload "jornada" alterando:
      | campo     | valor              |
      | descricao | {{descricaoUsada}} |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Já existe uma jornada cadastrada com a descrição: {{descricaoUsada}}"

  @negativo
  Cenário: Não permitir renomear para a descrição de outra jornada
    Dado que existe uma jornada comercial de 40 horas
    E eu guardo o campo "descricao" como "descricaoOutra"
    E que existe uma jornada comercial de 40 horas
    Quando eu enviar um PATCH para "/api/v1/jornadas/{{jornada}}" com o corpo:
      """
      {"descricao":"{{descricaoOutra}}"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Já existe outra jornada cadastrada com a descrição: {{descricaoOutra}}"

  @negativo
  Cenário: Aplicar as regras da CLT também na atualização
    Dado que existe uma jornada comercial de 40 horas
    Quando eu enviar um PATCH para "/api/v1/jornadas/{{jornada}}" com o payload "jornada" alterando:
      | campo        | valor     |
      | descricao    | <remover> |
      | dias.0.saida | 18:00     |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "A jornada diária não pode passar de 8 horas: MONDAY"

  @negativo
  Cenário: Exigir a descrição na busca por descrição
    Quando eu enviar um GET para "/api/v1/jornadas/descricao"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: descricao"

  @negativo
  Cenário: Informar descrição inexistente
    Quando eu enviar um GET para "/api/v1/jornadas/descricao?descricao=nao-existe-{{aleatorio}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve conter "Jornada não encontrada com a descrição: nao-existe-"

  @negativo
  Esquema do Cenário: Responder 404 para jornada inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/jornadas/inexistente" com o corpo:
      """
      {"toleranciaMinutos":5}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Jornada não encontrada: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | PATCH  |
      | DELETE |
