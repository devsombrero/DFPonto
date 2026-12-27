# language: pt
@integrado
Funcionalidade: Fluxo integrado entre os 12 serviços pelo gateway e pelo Kafka
  Como analista de ponto
  Quero cadastrar um colaborador, registrar o ponto da semana, um atestado e férias
  Para ver apuração e banco de horas recalculados pelos eventos de todos os serviços

  @smoke
  Cenário: Da admissão ao banco de horas passando por todos os serviços
    # msEmpresa, msCargo, msDepartamento e msTrabalhador publicam as referências do vínculo
    Dado que existe uma empresa ativa
    E que existe um cargo ativo
    E que existe um departamento ativo
    E que existe um colaborador ativo
    # msVinculoTrabalhador só aceita o contrato depois de receber os quatro eventos
    Quando eu enviar um POST para "/api/v1/vinculos" com o payload "vinculo" até receber o status 201
    E eu guardo o campo "id" como "vinculo"
    Então o campo "status" deve ser "ATIVO"
    # msJornada e msEscalaTrabalhador: a semana passada segue a jornada comercial
    Dado que existe uma jornada comercial de 40 horas
    Quando eu enviar um POST para "/api/v1/escalas" com o payload "escala" até receber o status 201 alterando:
      | campo      | valor               |
      | dataInicio | {{data:semana-1}}   |
      | dataFim    | {{data:semana-1+6}} |
    E eu consultar "/api/v1/escalas/vigente?vinculoId={{vinculo}}&data={{data:semana-1+2}}" até o campo "jornadaId" ser "{{jornada}}"
    # msApuracaoDiaria recebe a escala e apura a semana inteira como falta; msBancoHoras debita
    E eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+4}}" até o campo "situacao" ser "FALTA"
    E eu consultar "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}" até o campo "saldoMinutos" ser "-2400"
    E eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+5}}" até o campo "situacao" ser "FOLGA"
    # msMarcacaoPonto: segunda normal e terça com uma hora extra
    Dado que o colaborador bateu o ponto em "{{data:semana-1}}" às "08:00, 12:00, 13:00, 17:00"
    E que o colaborador bateu o ponto em "{{data:semana-1+1}}" às "08:00, 12:00, 13:00, 18:00"
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1}}" até o campo "situacao" ser "NORMAL"
    Então o campo "saldoMinutos" deve ser "0"
    Quando eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+1}}" até o campo "minutosExtras" ser "60"
    # msAfastamento: atestado na quarta
    Quando eu enviar um POST para "/api/v1/afastamentos" com o payload "afastamento" até receber o status 201 alterando:
      | campo      | valor               |
      | dataInicio | {{data:semana-1+2}} |
      | dataFim    | {{data:semana-1+2}} |
    E eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+2}}" até o campo "situacao" ser "AFASTADO"
    Então o campo "saldoMinutos" deve ser "0"
    # msFerias: cinco dias a partir de quinta
    Quando eu enviar um POST para "/api/v1/ferias" com o payload "ferias" até receber o status 201 alterando:
      | campo      | valor               |
      | dataInicio | {{data:semana-1+3}} |
      | dias       | 5                   |
    E eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+3}}" até o campo "situacao" ser "FERIAS"
    E eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+4}}" até o campo "situacao" ser "FERIAS"
    # msBancoHoras: sobra só a hora extra de terça
    E eu consultar "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}" até o campo "saldoMinutos" ser "60"
    E eu enviar um GET para "/api/v1/banco-horas/extrato?vinculoId={{vinculo}}&dataInicio={{data:semana-1}}&dataFim={{data:semana-1+6}}"
    Então o campo "lancamentos" deve ter 1 itens
    E o campo "lancamentos[0].lancamento.tipo" deve ser "CREDITO"
    E o campo "lancamentos[0].lancamento.data" deve ser "{{data:semana-1+1}}"
    E o campo "saldoFinal" deve ser "60"
    # Cancelar as férias devolve a falta de quinta e sexta
    Quando eu enviar um GET para "/api/v1/ferias/vinculo?vinculoId={{vinculo}}"
    E eu guardo o campo "[0].id" como "ferias"
    E eu enviar um PATCH para "/api/v1/ferias/{{ferias}}/cancelamento" com o corpo:
      """
      {"motivo":"Férias remarcadas"}
      """
    Então o status da resposta deve ser 200
    Quando eu consultar "/api/v1/banco-horas/saldo?vinculoId={{vinculo}}" até o campo "saldoMinutos" ser "-900"
    E eu consultar "/api/v1/apuracoes?vinculoId={{vinculo}}&data={{data:semana-1+3}}" até o campo "situacao" ser "FALTA"
    # O desligamento chega a msMarcacaoPonto, que deixa de aceitar batidas
    Quando eu enviar um PATCH para "/api/v1/vinculos/{{vinculo}}/desligamento" com o corpo:
      """
      {"dataDemissao":"{{data:hoje}}","motivoDesligamento":"Fim do contrato"}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um POST para "/api/v1/marcacoes" com o payload "marcacao" até receber a mensagem "Vínculo não encontrado ou inativo"
    Então o status da resposta deve ser 422
