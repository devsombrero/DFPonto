# language: pt
@cargo
Funcionalidade: msCargo - cadastro de cargos
  Como administrador do DFPonto
  Quero manter os cargos com o CBO
  Para associá-los aos contratos de trabalho

  @smoke @positivo
  Cenário: Cadastrar um cargo
    Quando eu enviar um POST para "/api/v1/cargos" com o corpo:
      """
      {"nome":"Cargo {{aleatorio>nome}}","cbo":"252105","descricao":"Analista","nivel":"PLENO"}
      """
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E o campo "status" deve ser "ATIVO"
    E o campo "cbo" deve ser "252105"

  @positivo
  Cenário: Buscar um cargo pelo id
    Dado que existe um cargo ativo
    Quando eu enviar um GET para "/api/v1/cargos/{{cargo}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{cargo}}"

  @positivo
  Cenário: Listar cargos filtrando pelo status
    Dado que existe um cargo ativo
    Quando eu enviar um GET para "/api/v1/cargos?status=ATIVO&tamanhoPagina=100"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E a lista "conteudo.status" não deve conter "INATIVO"

  @positivo
  Cenário: Atualizar parcialmente e inativar um cargo
    Dado que existe um cargo ativo
    Quando eu enviar um PATCH para "/api/v1/cargos/{{cargo}}" com o corpo:
      """
      {"descricao":"Nova descrição","status":"INATIVO"}
      """
    Então o status da resposta deve ser 200
    E o campo "descricao" deve ser "Nova descrição"
    E o campo "status" deve ser "INATIVO"
    E o campo "nome" deve ser "Analista E2E {{nomeCargo}}"

  @positivo
  Cenário: Excluir um cargo
    Dado que existe um cargo ativo
    Quando eu enviar um DELETE para "/api/v1/cargos/{{cargo}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/cargos/{{cargo}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Cargo não encontrado: {{cargo}}"

  @negativo
  Cenário: Não permitir nome de cargo repetido, mesmo com outra caixa
    Dado que existe um cargo ativo
    Quando eu enviar um POST para "/api/v1/cargos" com o corpo:
      """
      {"nome":"analista e2e {{nomeCargo}}","cbo":"252105"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve conter "Já existe um cargo cadastrado com o nome"

  @negativo
  Cenário: Não permitir renomear para o nome de outro cargo
    Dado que existe um cargo ativo
    E eu guardo o campo "nome" como "nomeOutro"
    E que existe um cargo ativo
    Quando eu enviar um PATCH para "/api/v1/cargos/{{cargo}}" com o corpo:
      """
      {"nome":"{{nomeOutro}}"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve conter "Já existe outro cargo cadastrado com o nome"

  @negativo
  Esquema do Cenário: Validar o cadastro de cargo (<caso>)
    Quando eu enviar um POST para "/api/v1/cargos" com o corpo:
      """
      <corpo>
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | caso         | corpo                          | detalhe                      |
      | sem nome     | {"cbo":"252105"}               | nome: Nome é obrigatório     |
      | sem CBO      | {"nome":"X {{aleatorio}}"}     | cbo: CBO é obrigatório       |
      | CBO inválido | {"nome":"X","cbo":"12A"}       | cbo: CBO deve ter 6 dígitos  |

  @negativo
  Cenário: Validar o CBO na atualização
    Dado que existe um cargo ativo
    Quando eu enviar um PATCH para "/api/v1/cargos/{{cargo}}" com o corpo:
      """
      {"cbo":"1"}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "cbo: CBO deve ter 6 dígitos"

  @negativo
  Cenário: Recusar status inválido no filtro
    Quando eu enviar um GET para "/api/v1/cargos?status=QUALQUER"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve conter "status"

  @negativo
  Esquema do Cenário: Responder 404 para cargo inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/cargos/inexistente" com o corpo:
      """
      {"descricao":"X"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Cargo não encontrado: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | PATCH  |
      | DELETE |
