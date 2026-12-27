# language: pt
@departamento
Funcionalidade: msDepartamento - cadastro de departamentos
  Como administrador do DFPonto
  Quero manter os departamentos com código e centro de custo
  Para organizar os contratos de trabalho

  @smoke @positivo
  Cenário: Cadastrar um departamento
    Quando eu enviar um POST para "/api/v1/departamentos" com o corpo:
      """
      {"nome":"Financeiro","codigo":"{{aleatorio>codigo}}","centroCusto":"CC-10"}
      """
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E o campo "status" deve ser "ATIVO"
    E o campo "codigo" deve ser "{{codigo}}"

  @positivo
  Cenário: Buscar um departamento pelo id
    Dado que existe um departamento ativo
    Quando eu enviar um GET para "/api/v1/departamentos/{{departamento}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{departamento}}"

  @positivo
  Cenário: Buscar um departamento pelo código
    Dado que existe um departamento ativo
    Quando eu enviar um GET para "/api/v1/departamentos/codigo?codigo={{codigoDepartamento}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{departamento}}"

  @positivo
  Cenário: Listar departamentos filtrando pelo status
    Dado que existe um departamento ativo
    Quando eu enviar um GET para "/api/v1/departamentos?status=ATIVO&tamanhoPagina=100"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E a lista "conteudo.status" não deve conter "INATIVO"

  @positivo
  Cenário: Atualizar parcialmente e inativar um departamento
    Dado que existe um departamento ativo
    Quando eu enviar um PATCH para "/api/v1/departamentos/{{departamento}}" com o corpo:
      """
      {"centroCusto":"CC-200","status":"INATIVO"}
      """
    Então o status da resposta deve ser 200
    E o campo "centroCusto" deve ser "CC-200"
    E o campo "status" deve ser "INATIVO"
    E o campo "codigo" deve ser "{{codigoDepartamento}}"

  @positivo
  Cenário: Excluir um departamento
    Dado que existe um departamento ativo
    Quando eu enviar um DELETE para "/api/v1/departamentos/{{departamento}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/departamentos/{{departamento}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Departamento não encontrado: {{departamento}}"

  @negativo
  Cenário: Não permitir código de departamento repetido
    Dado que existe um departamento ativo
    Quando eu enviar um POST para "/api/v1/departamentos" com o corpo:
      """
      {"nome":"Outro","codigo":"{{codigoDepartamento}}"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve conter "Já existe um departamento cadastrado com o código"

  @negativo
  Cenário: Não permitir trocar para o código de outro departamento
    Dado que existe um departamento ativo
    E eu guardo o campo "codigo" como "codigoOutro"
    E que existe um departamento ativo
    Quando eu enviar um PATCH para "/api/v1/departamentos/{{departamento}}" com o corpo:
      """
      {"codigo":"{{codigoOutro}}"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve conter "Já existe outro departamento cadastrado com o código"

  @negativo
  Esquema do Cenário: Validar o cadastro de departamento (<caso>)
    Quando eu enviar um POST para "/api/v1/departamentos" com o corpo:
      """
      <corpo>
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | caso            | corpo                                | detalhe                                                      |
      | sem nome        | {"codigo":"ABC"}                     | nome: Nome é obrigatório                                     |
      | sem código      | {"nome":"X"}                         | codigo: Código é obrigatório                                 |
      | código minúsculo | {"nome":"X","codigo":"abc"}         | codigo: Código deve ter até 10 letras maiúsculas ou dígitos  |
      | código longo    | {"nome":"X","codigo":"ABCDEFGHIJK"}  | codigo: Código deve ter até 10 letras maiúsculas ou dígitos  |

  @negativo
  Cenário: Exigir o código na busca por código
    Quando eu enviar um GET para "/api/v1/departamentos/codigo"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: codigo"

  @negativo
  Cenário: Informar código inexistente
    Quando eu enviar um GET para "/api/v1/departamentos/codigo?codigo=ZZZZZZZZZZ"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve conter "Departamento não encontrado"

  @negativo
  Esquema do Cenário: Responder 404 para departamento inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/departamentos/inexistente" com o corpo:
      """
      {"descricao":"X"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Departamento não encontrado: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | PATCH  |
      | DELETE |
