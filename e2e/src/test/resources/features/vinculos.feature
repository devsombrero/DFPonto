# language: pt
@vinculo
Funcionalidade: msVinculoTrabalhador - contrato CLT
  Como analista de RH
  Quero registrar o contrato de trabalho do colaborador
  Para ligar a pessoa ao empregador, ao cargo e ao departamento

  Contexto:
    Dado que existe uma empresa ativa
    E que existe um cargo ativo
    E que existe um departamento ativo
    E que existe um colaborador ativo

  @smoke @positivo
  Cenário: Cadastrar um vínculo com as referências replicadas pelo Kafka
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber o status 201
    Então a resposta deve conter um id
    E o campo "status" deve ser "ATIVO"
    E o campo "trabalhadorId" deve ser "{{colaborador}}"
    E o campo "empresaId" deve ser "{{empresa}}"
    E o campo "matricula" deve ser "{{matricula}}"

  @positivo
  Cenário: Cadastrar um contrato de experiência dentro do prazo
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber o status 201 alterando:
      | campo           | valor              |
      | tipoContrato    | EXPERIENCIA        |
      | dataAdmissao    | {{data:hoje-30}}   |
      | dataFimPrevista | {{data:hoje+59}}   |
    Então o campo "tipoContrato" deve ser "EXPERIENCIA"

  @positivo
  Cenário: Consultar o vínculo por id, por trabalhador e na listagem
    Dado que existe um vínculo ativo
    Quando eu enviar um GET para "/api/v1/vinculos/{{vinculo}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{vinculo}}"
    Quando eu enviar um GET para "/api/v1/vinculos/trabalhador?trabalhadorId={{colaborador}}"
    Então o status da resposta deve ser 200
    E a lista "id" deve conter "{{vinculo}}"
    Quando eu enviar um GET para "/api/v1/vinculos?tamanhoPagina=5"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"

  @positivo
  Cenário: Atualizar o salário e afastar o vínculo
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}" com o corpo:
      """
      {"salario":4200.50,"status":"AFASTADO"}
      """
    Então o status da resposta deve ser 200
    E o campo "salario" deve ser "4200.5"
    E o campo "status" deve ser "AFASTADO"
    E o campo "matricula" deve ser "{{matricula}}"

  @positivo
  Cenário: Desligar um vínculo
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"Pedido de demissão"}
      """
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "DESLIGADO"
    E o campo "dataDemissao" deve ser "{{data:hoje}}"
    E o campo "motivoDesligamento" deve ser "Pedido de demissão"

  @positivo
  Cenário: Excluir um vínculo
    Dado que existe um vínculo ativo
    Quando eu enviar um DELETE para "/api/v1/vinculos/{{vinculo}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/vinculos/{{vinculo}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Vínculo não encontrado: {{vinculo}}"

  @negativo
  Esquema do Cenário: Recusar referência inexistente (<referencia>)
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber a mensagem "<mensagem>" alterando:
      | campo        | valor       |
      | <referencia> | inexistente |
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | referencia     | mensagem                                        |
      | trabalhadorId  | Trabalhador não encontrado ou inativo: inexistente  |
      | empresaId      | Empresa não encontrada ou inativa: inexistente      |
      | cargoId        | Cargo não encontrado ou inativo: inexistente        |
      | departamentoId | Departamento não encontrado ou inativo: inexistente |

  @negativo
  Cenário: Recusar empresa inativada depois da réplica pelo Kafka
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/empresas/{{empresa}}" com o corpo:
      """
      {"status":"INATIVA"}
      """
    Então o status da resposta deve ser 200
    Dado que existe um colaborador ativo
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber a mensagem "Empresa não encontrada ou inativa"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Empresa não encontrada ou inativa: {{empresa}}"

  @negativo
  Cenário: Não permitir dois vínculos ativos do trabalhador na mesma empresa
    Dado que existe um vínculo ativo
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O trabalhador já possui um vínculo ATIVO nesta empresa"

  @negativo
  Cenário: Não permitir repetir a matrícula na mesma empresa
    Dado que existe um vínculo ativo
    E eu guardo o campo "matricula" como "matriculaUsada"
    E que existe um colaborador ativo
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber a mensagem "Já existe um vínculo com a matrícula" alterando:
      | campo     | valor              |
      | matricula | {{matriculaUsada}} |
    Então a mensagem de erro deve conter "Já existe um vínculo com a matrícula {{matriculaUsada}}"

  @negativo
  Esquema do Cenário: Validar o prazo do contrato (<caso>)
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber a mensagem "<mensagem>" alterando:
      | campo           | valor        |
      | tipoContrato    | <tipo>       |
      | dataAdmissao    | {{data:hoje-10}} |
      | dataFimPrevista | <fim>        |
    Então a mensagem de erro deve conter "<mensagem>"

    Exemplos:
      | caso                    | tipo        | fim               | mensagem                                                   |
      | determinado sem fim     | DETERMINADO | <remover>         | Data de fim prevista é obrigatória para contrato DETERMINADO |
      | fim antes da admissão   | DETERMINADO | {{data:hoje-20}}  | Data de fim prevista deve ser posterior à data de admissão   |
      | experiência acima de 90 | EXPERIENCIA | {{data:hoje+100}} | Contrato EXPERIENCIA deve terminar até                       |
      | determinado acima de 2a | DETERMINADO | {{data:hoje+800}} | Contrato DETERMINADO deve terminar até                       |

  @negativo
  Esquema do Cenário: Validar os campos do cadastro (<campo>)
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" alterando:
      | campo   | valor   |
      | <campo> | <valor> |
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo               | valor                  | detalhe                                                                  |
      | trabalhadorId       | <remover>              | trabalhadorId: Trabalhador é obrigatório                                 |
      | empresaId           | <remover>              | empresaId: Empresa é obrigatória                                         |
      | cargoId             | <remover>              | cargoId: Cargo é obrigatório                                             |
      | departamentoId      | <remover>              | departamentoId: Departamento é obrigatório                               |
      | matricula           | {{texto:21}}           | matricula: Matrícula deve ter no máximo 20 caracteres                    |
      | tipoContrato        | <remover>              | tipoContrato: Tipo de contrato é obrigatório                             |
      | dataAdmissao        | <remover>              | dataAdmissao: Data de admissão é obrigatória                             |
      | salario             | 0                      | salario: Salário deve ser maior que zero                                 |
      | cargaHorariaSemanal | 2641                   | cargaHorariaSemanal: Carga horária semanal não pode passar de 44 horas (2640 minutos) |

  @negativo
  Cenário: Não desligar pelo PATCH de atualização
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}" com o corpo:
      """
      {"status":"DESLIGADO"}
      """
    Então a mensagem de erro deve ser "Para desligar o vínculo use PATCH /api/v1/vinculos/{id}/desligamento"

  @negativo
  Cenário: Não alterar nem desligar de novo um vínculo desligado
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"Fim do contrato"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}" com o corpo:
      """
      {"salario":5000}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Vínculo desligado não pode ser alterado"
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"Fim do contrato"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O vínculo já está desligado"

  @negativo
  Cenário: Não desligar com demissão anterior à admissão
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje-900}}","motivoDesligamento":"Erro"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "A data de demissão não pode ser anterior à data de admissão"

  @negativo
  Cenário: Exigir data e motivo no desligamento
    Dado que existe um vínculo ativo
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "dataDemissao: Data de demissão é obrigatória"
    E os detalhes do erro devem conter "motivoDesligamento: Motivo do desligamento é obrigatório"

  @negativo
  Cenário: Exigir o trabalhador na busca por trabalhador
    Quando eu enviar um GET para "/api/v1/vinculos/trabalhador"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: trabalhadorId"

  @negativo
  Esquema do Cenário: Responder 404 para vínculo inexistente (<metodo> <sufixo>)
    Quando eu enviar um <metodo> para "/api/v1/vinculos/inexistente<sufixo>" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"X","salario":1}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Vínculo não encontrado: inexistente"

    Exemplos:
      | metodo | sufixo        |
      | GET    |               |
      | PATCH  |               |
      | PATCH  | /desligamento |
      | DELETE |               |
