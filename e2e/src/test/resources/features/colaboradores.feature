# language: pt
@trabalhador
Funcionalidade: msTrabalhador - cadastro de colaboradores
  Como analista de RH
  Quero cadastrar o colaborador em etapas
  Para saber quem é a pessoa antes de contratá-la

  @smoke @positivo
  Cenário: Percorrer todas as etapas do cadastro até a finalização
    Quando eu enviar um POST para "/api/v1/colaboradores"
    Então o status da resposta deve ser 201
    E o campo "etapaCadastro" deve ser "DADOS_PESSOAIS"
    E eu guardo o campo "cadastroId" como "cadastro"
    Quando eu enviar um PATCH para "/api/v1/colaboradores/dados-pessoais" com o corpo:
      """
      {"cadastroId":"{{cadastro}}","nome":"Maria E2E","cpf":{"cpf":"{{cpf>cpf}}"},"pisPasep":{"pisPasep":"{{pis>pis}}"},
       "dataNascimento":"1990-05-10","sexo":"F","estadoCivil":"SOLTEIRO","nacionalidade":"Brasileira"}
      """
    Então o status da resposta deve ser 200
    E o campo "etapaCadastro" deve ser "CONTATOS"
    Quando eu enviar um PATCH para "/api/v1/colaboradores/contatos" com o corpo:
      """
      {"cadastroId":"{{cadastro}}","contatos":{"celular":"11999990000"}}
      """
    Então o status da resposta deve ser 200
    E o campo "etapaCadastro" deve ser "ENDERECOS"
    Quando eu enviar um PATCH para "/api/v1/colaboradores/enderecos" com o corpo:
      """
      {"cadastroId":"{{cadastro}}","endereco":{"cidade":"São Paulo","uf":"SP"}}
      """
    Então o status da resposta deve ser 200
    E o campo "etapaCadastro" deve ser "DOCUMENTOS"
    Quando eu enviar um PATCH para "/api/v1/colaboradores/documentos" com o corpo:
      """
      {"cadastroId":"{{cadastro}}","documentos":{"ctpsNumero":"1234567"}}
      """
    Então o status da resposta deve ser 200
    Quando eu enviar um PATCH para "/api/v1/colaboradores/finalizacao" com o corpo:
      """
      {"cadastroId":"{{cadastro}}"}
      """
    Então o status da resposta deve ser 200
    E o campo "etapaCadastro" deve ser "FINALIZADO"
    E eu guardo o campo "cadastroId" como "colaborador"
    Quando eu enviar um GET para "/api/v1/colaboradores/{{colaborador}}"
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "ATIVO"
    E o campo "cpf.cpf" deve ser "{{cpf}}"
    E o campo "nome" deve ser "Maria E2E"

  @positivo
  Cenário: Buscar colaboradores pelo CPF
    Dado que existe um colaborador ativo
    Quando eu enviar um GET para "/api/v1/colaboradores?cpf={{cpf}}"
    Então o status da resposta deve ser 200
    E o campo "conteudo" deve ter 1 itens
    E o campo "conteudo[0].id" deve ser "{{colaborador}}"

  @positivo
  Cenário: Buscar colaboradores pelo nome
    Dado que existe um colaborador ativo
    Quando eu enviar um GET para "/api/v1/colaboradores?nome={{nomeColaborador}}"
    Então o status da resposta deve ser 200
    E a lista "conteudo.id" deve conter "{{colaborador}}"

  @positivo
  Cenário: Atualizar parcialmente um colaborador
    Dado que existe um colaborador ativo
    Quando eu enviar um PATCH para "/api/v1/colaboradores/{{colaborador}}" com o corpo:
      """
      {"nomeSocial":"Mari","estadoCivil":"CASADO"}
      """
    Então o status da resposta deve ser 200
    E o campo "nomeSocial" deve ser "Mari"
    E o campo "estadoCivil" deve ser "CASADO"
    E o campo "cpf.cpf" deve ser "{{cpf}}"

  @positivo
  Cenário: Excluir um colaborador
    Dado que existe um colaborador ativo
    Quando eu enviar um DELETE para "/api/v1/colaboradores/{{colaborador}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/colaboradores/{{colaborador}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Colaborador não encontrado: {{colaborador}}"

  @negativo
  Cenário: Não permitir dois colaboradores com o mesmo CPF
    Dado que existe um colaborador ativo
    Quando eu enviar um POST para "/api/v1/colaboradores"
    E eu guardo o campo "cadastroId" como "outroCadastro"
    E eu enviar um PATCH para "/api/v1/colaboradores/dados-pessoais" com o corpo:
      """
      {"cadastroId":"{{outroCadastro}}","nome":"Outra Pessoa","cpf":{"cpf":"{{cpf}}"}}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve conter "Já existe um colaborador cadastrado com o CPF"

  @negativo
  Esquema do Cenário: Recusar documento inválido nos dados pessoais (<caso>)
    Quando eu enviar um POST para "/api/v1/colaboradores"
    E eu guardo o campo "cadastroId" como "cadastro"
    E eu enviar um PATCH para "/api/v1/colaboradores/dados-pessoais" com o corpo:
      """
      {"cadastroId":"{{cadastro}}","nome":"Pessoa","cpf":{"cpf":"<cpf>"},"pisPasep":{"pisPasep":"<pis>"}}
      """
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "<mensagem>"

    Exemplos:
      | caso                    | cpf         | pis         | mensagem                         |
      | CPF com dígito inválido | 12345678900 | {{pis}}     | CPF inválido: 12345678900        |
      | CPF com dígitos iguais  | 11111111111 | {{pis}}     | CPF inválido: 11111111111        |
      | PIS/PASEP inválido      | {{cpf}}     | 12345678901 | PIS/PASEP inválido: 12345678901  |

  @negativo
  Cenário: Exigir o CPF nos dados pessoais
    Quando eu enviar um POST para "/api/v1/colaboradores"
    E eu guardo o campo "cadastroId" como "cadastro"
    E eu enviar um PATCH para "/api/v1/colaboradores/dados-pessoais" com o corpo:
      """
      {"cadastroId":"{{cadastro}}","nome":"Pessoa"}
      """
    Então o status da resposta deve ser 400

  @negativo
  Cenário: Não finalizar o cadastro sem os dados pessoais
    Quando eu enviar um POST para "/api/v1/colaboradores"
    E eu guardo o campo "cadastroId" como "cadastro"
    E eu enviar um PATCH para "/api/v1/colaboradores/finalizacao" com o corpo:
      """
      {"cadastroId":"{{cadastro}}"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Os dados pessoais devem ser registrados antes da finalização do cadastro"

  @negativo
  Esquema do Cenário: Recusar etapa de cadastro inexistente (<etapa>)
    Quando eu enviar um PATCH para "/api/v1/colaboradores/<etapa>" com o corpo:
      """
      <corpo>
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Não foi encontrado um cadastro com esse cadastroId: inexistente"

    Exemplos:
      | etapa          | corpo                                                                       |
      | dados-pessoais | {"cadastroId":"inexistente","nome":"X","cpf":{"cpf":"{{cpf}}"}}            |
      | contatos       | {"cadastroId":"inexistente","contatos":{"celular":"11999990000"}}           |
      | enderecos      | {"cadastroId":"inexistente","endereco":{"cidade":"São Paulo","uf":"SP"}}    |
      | documentos     | {"cadastroId":"inexistente","documentos":{"ctpsNumero":"1"}}                |
      | finalizacao    | {"cadastroId":"inexistente"}                                                |

  @negativo
  Cenário: Recusar corpo malformado
    Quando eu enviar um PATCH para "/api/v1/colaboradores/contatos" com o corpo:
      """
      {"cadastroId":
      """
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Corpo da requisição ausente ou malformado"

  @negativo
  Cenário: Recusar paginação inválida
    Quando eu enviar um GET para "/api/v1/colaboradores?tamanho=0"
    Então o status da resposta deve ser 400

  @negativo
  Esquema do Cenário: Responder 404 para colaborador inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/colaboradores/inexistente" com o corpo:
      """
      {"nomeSocial":"X"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Colaborador não encontrado: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | PATCH  |
      | DELETE |
