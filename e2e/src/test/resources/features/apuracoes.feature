# language: pt
@apuracao
Funcionalidade: msApuracaoDiaria - cálculo diário
  Como analista de ponto
  Quero que cada dia seja apurado automaticamente pelos eventos do Kafka
  Para conhecer horas trabalhadas, extras, atrasos e faltas

  Contexto:
    Dado que existe um vínculo ativo seguindo a jornada comercial
    Quando eu enviar um POST para "/api/v1/apuracoes/reprocessamento" até o campo "[0].situacao" ser "FALTA" com o corpo:
      """
      {"vinculoId":"{{vinculo}}","dataInicio":"{{data:semana-2}}","dataFim":"{{data:semana-2}}"}
      """

  @smoke @positivo
  Cenário: Apurar falta em dia útil sem batidas pelo reprocessamento
    Então o campo "[0].minutosPrevistos" deve ser "480"
    E o campo "[0].minutosTrabalhados" deve ser "0"
    E o campo "[0].saldoMinutos" deve ser "-480"
    E o campo "[0].data" deve ser "{{data:semana-2}}"

  @positivo
  Cenário: Apurar dia normal a partir das batidas
    Dado que o colaborador bateu o ponto em "{{data:semana-1}}" às "08:00, 12:00, 13:00, 17:00"
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1}}" até o campo "minutosTrabalhados" ser "480"
    Então o campo "situacao" deve ser "NORMAL"
    E o campo "saldoMinutos" deve ser "0"
    E o campo "inconsistente" deve ser "false"
    E o campo "marcacoes" deve ter 4 itens
    E eu guardo o campo "id" como "apuracao"
    Quando eu enviar um GET para "/api/v1/apuracoes/{{apuracao}}"
    Então o status da resposta deve ser 200
    E o campo "data" deve ser "{{data:semana-1}}"

  @positivo
  Esquema do Cenário: Calcular o saldo do dia (<caso>)
    Dado que o colaborador bateu o ponto em "{{data:semana-1+<dia>}}" às "<batidas>"
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+<dia>}}" até o campo "minutosTrabalhados" ser "<trabalhados>"
    Então o campo "situacao" deve ser "<situacao>"
    E o campo "minutosExtras" deve ser "<extras>"
    E o campo "minutosAtraso" deve ser "<atraso>"
    E o campo "saldoMinutos" deve ser "<saldo>"
    E o campo "inconsistente" deve ser "<inconsistente>"

    Exemplos:
      | caso                    | dia | batidas                     | trabalhados | situacao | extras | atraso | saldo | inconsistente |
      | hora extra              | 1   | 08:00, 12:00, 13:00, 18:00  | 540         | NORMAL   | 60     | 0      | 60    | false         |
      | atraso                  | 2   | 08:30, 12:00, 13:00, 17:00  | 450         | NORMAL   | 0      | 30     | -30   | false         |
      | dentro da tolerância    | 3   | 08:05, 12:00, 13:00, 17:00  | 475         | NORMAL   | 0      | 0      | 0     | false         |
      | trabalho na folga       | 5   | 08:00, 10:00                | 120         | FOLGA    | 120    | 0      | 120   | false         |

  @positivo
  Cenário: Marcar como inconsistente o dia com batidas ímpares
    Dado que o colaborador bateu o ponto em "{{data:semana-1+4}}" às "08:00, 12:00, 13:00"
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+4}}" até o campo "marcacoes.size()" ser "3"
    Então o campo "inconsistente" deve ser "true"

  @positivo
  Cenário: Recalcular o dia quando uma batida é desconsiderada
    Dado que o colaborador bateu o ponto em "{{data:semana-1}}" às "08:00, 12:00, 13:00, 17:00"
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1}}" até o campo "minutosTrabalhados" ser "480"
    E eu enviar um PATCH para "/api/v1/marcacoes/{{marcacao}}/desconsideracao" com o corpo:
      """
      {"justificativa":"Saída registrada por engano"}
      """
    Então o status da resposta deve ser 200
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1}}" até o campo "inconsistente" ser "true"
    Então o campo "marcacoes" deve ter 3 itens

  @positivo
  Cenário: Listar as apurações do vínculo no período
    Quando eu enviar um GET para "/api/v1/apuracoes?vinculoId={{vinculo}}&dataInicio={{data:semana-2}}&dataFim={{data:semana-2+6}}"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E o campo "conteudo[0].data" deve ser "{{data:semana-2}}"

  @negativo
  Esquema do Cenário: Recusar reprocessamento inválido (<caso>)
    Quando eu enviar um POST para "/api/v1/apuracoes/reprocessamento" com o corpo:
      """
      {"vinculoId":"<vinculo>","dataInicio":"<inicio>","dataFim":"<fim>"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | caso               | vinculo     | inicio            | fim              | mensagem                                                |
      | data futura        | {{vinculo}} | {{data:hoje}}     | {{data:hoje+1}}  | Não é possível reprocessar datas futuras                |
      | mais de 62 dias    | {{vinculo}} | {{data:hoje-100}} | {{data:hoje-1}}  | O período de reprocessamento deve ter no máximo 62 dias |
      | período invertido  | {{vinculo}} | {{data:hoje-1}}   | {{data:hoje-2}}  | Data de fim não pode ser anterior à data de início      |
      | vínculo inexistente | inexistente | {{data:hoje-2}}  | {{data:hoje-1}}  | Vínculo não encontrado: inexistente                     |

  @negativo
  Esquema do Cenário: Validar o corpo do reprocessamento (<campo>)
    Quando eu enviar um POST para "/api/v1/apuracoes/reprocessamento" com o corpo:
      """
      {"vinculoId":"{{vinculo}}","dataInicio":"{{data:hoje-2}}","dataFim":"{{data:hoje-1}}","<campo>":null}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo      | detalhe                                  |
      | vinculoId  | vinculoId: Vínculo é obrigatório         |
      | dataInicio | dataInicio: Data de início é obrigatória |
      | dataFim    | dataFim: Data de fim é obrigatória       |

  @negativo
  Cenário: Informar dia sem apuração por estar fora da escala
    Quando eu enviar um GET para "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:hoje-900}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve conter "Apuração não encontrada para o vínculo {{vinculo}}"

  @negativo
  Cenário: Responder 404 para apuração inexistente
    Quando eu enviar um GET para "/api/v1/apuracoes/inexistente"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Apuração não encontrada: inexistente"

  @negativo
  Cenário: Exigir o vínculo na consulta de apurações
    Quando eu enviar um GET para "/api/v1/apuracoes?data={{data:hoje}}"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: vinculoId"
