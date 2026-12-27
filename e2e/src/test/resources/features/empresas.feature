# language: pt
@empresa
Funcionalidade: msEmpresa - cadastro de empregadores
  Como administrador do DFPonto
  Quero manter o cadastro das empresas
  Para vincular os trabalhadores ao empregador

  @smoke @positivo
  Cenário: Cadastrar uma empresa
    Quando eu enviar um POST para "/api/v1/empresas" com o corpo:
      """
      {"razaoSocial":"Empresa E2E Ltda","cnpj":"{{cnpj>cnpj}}","email":"rh@e2e.com.br","telefone":"1133334444",
       "endereco":{"logradouro":"Rua A","numero":"10","bairro":"Centro","cidade":"São Paulo","uf":"SP","cep":"01001000"}}
      """
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E a resposta deve seguir o contrato "empresa"
    E o campo "status" deve ser "ATIVA"
    E o campo "cnpj" deve ser "{{cnpj}}"

  @positivo
  Cenário: Buscar uma empresa pelo id
    Dado que existe uma empresa ativa
    Quando eu enviar um GET para "/api/v1/empresas/{{empresa}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{empresa}}"
    E a resposta deve seguir o contrato "empresa"

  @positivo
  Cenário: Buscar uma empresa pelo CNPJ
    Dado que existe uma empresa ativa
    Quando eu enviar um GET para "/api/v1/empresas/cnpj?cnpj={{cnpj}}"
    Então o status da resposta deve ser 200
    E o campo "id" deve ser "{{empresa}}"

  @positivo
  Cenário: Listar empresas paginadas
    Dado que existe uma empresa ativa
    Quando eu enviar um GET para "/api/v1/empresas?tamanhoPagina=5&paginaAtual=0"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E o campo "tamanhoPagina" deve ser "5"

  @positivo
  Cenário: Atualizar parcialmente o endereço sem perder os demais campos
    Dado que existe uma empresa ativa
    Quando eu enviar um PATCH para "/api/v1/empresas/{{empresa}}" com o corpo:
      """
      {"nomeFantasia":"Nova Fantasia","endereco":{"numero":"2000"}}
      """
    Então o status da resposta deve ser 200
    E o campo "nomeFantasia" deve ser "Nova Fantasia"
    E o campo "endereco.numero" deve ser "2000"
    E o campo "endereco.logradouro" deve ser "Avenida Paulista"
    E o campo "cnpj" deve ser "{{cnpj}}"

  @positivo
  Cenário: Inativar uma empresa
    Dado que existe uma empresa ativa
    Quando eu enviar um PATCH para "/api/v1/empresas/{{empresa}}" com o corpo:
      """
      {"status":"INATIVA"}
      """
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "INATIVA"

  @positivo
  Cenário: Excluir uma empresa
    Dado que existe uma empresa ativa
    Quando eu enviar um DELETE para "/api/v1/empresas/{{empresa}}"
    Então o status da resposta deve ser 204
    Quando eu enviar um GET para "/api/v1/empresas/{{empresa}}"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Empresa não encontrada: {{empresa}}"

  @negativo
  Cenário: Não permitir duas empresas com o mesmo CNPJ
    Dado que existe uma empresa ativa
    Quando eu enviar um POST para "/api/v1/empresas" com o corpo:
      """
      {"razaoSocial":"Outra Ltda","cnpj":"{{cnpj}}","email":"rh@e2e.com.br","telefone":"1133334444",
       "endereco":{"logradouro":"Rua A","numero":"10","bairro":"Centro","cidade":"São Paulo","uf":"SP","cep":"01001000"}}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Já existe uma empresa cadastrada com o CNPJ: {{cnpj}}"

  @negativo
  Cenário: Não permitir trocar o CNPJ para o de outra empresa
    Dado que existe uma empresa ativa
    E eu guardo o campo "cnpj" como "cnpjOutra"
    E que existe uma empresa ativa
    Quando eu enviar um PATCH para "/api/v1/empresas/{{empresa}}" com o corpo:
      """
      {"cnpj":"{{cnpjOutra}}"}
      """
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Já existe outra empresa cadastrada com o CNPJ: {{cnpjOutra}}"

  @negativo
  Esquema do Cenário: Validar os campos obrigatórios do cadastro (<campo>)
    Quando eu enviar um POST para "/api/v1/empresas" com o corpo:
      """
      <corpo>
      """
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Erro de validação dos campos da requisição"
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo       | corpo                                                                                                                                                                                    | detalhe                                     |
      | razaoSocial | {"cnpj":"{{cnpj}}","email":"a@b.com","telefone":"1","endereco":{"logradouro":"a","numero":"1","bairro":"b","cidade":"c","uf":"SP","cep":"01001000"}}                                    | razaoSocial: Razão social é obrigatória     |
      | cnpj        | {"razaoSocial":"X","cnpj":"123","email":"a@b.com","telefone":"1","endereco":{"logradouro":"a","numero":"1","bairro":"b","cidade":"c","uf":"SP","cep":"01001000"}}                       | cnpj: CNPJ deve ter 14 dígitos              |
      | email       | {"razaoSocial":"X","cnpj":"{{cnpj}}","email":"invalido","telefone":"1","endereco":{"logradouro":"a","numero":"1","bairro":"b","cidade":"c","uf":"SP","cep":"01001000"}}                 | email: E-mail inválido                      |
      | telefone    | {"razaoSocial":"X","cnpj":"{{cnpj}}","email":"a@b.com","endereco":{"logradouro":"a","numero":"1","bairro":"b","cidade":"c","uf":"SP","cep":"01001000"}}                                 | telefone: Telefone é obrigatório            |
      | endereco    | {"razaoSocial":"X","cnpj":"{{cnpj}}","email":"a@b.com","telefone":"1"}                                                                                                                  | endereco: Endereço é obrigatório            |
      | uf          | {"razaoSocial":"X","cnpj":"{{cnpj}}","email":"a@b.com","telefone":"1","endereco":{"logradouro":"a","numero":"1","bairro":"b","cidade":"c","uf":"sp","cep":"01001000"}}                 | endereco.uf: UF deve ter duas letras maiúsculas |
      | cep         | {"razaoSocial":"X","cnpj":"{{cnpj}}","email":"a@b.com","telefone":"1","endereco":{"logradouro":"a","numero":"1","bairro":"b","cidade":"c","uf":"SP","cep":"123"}}                      | endereco.cep: CEP deve ter 8 dígitos        |

  @negativo
  Cenário: Validar o formato dos campos na atualização
    Dado que existe uma empresa ativa
    Quando eu enviar um PATCH para "/api/v1/empresas/{{empresa}}" com o corpo:
      """
      {"email":"invalido"}
      """
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "email: E-mail inválido"

  @negativo
  Cenário: Recusar corpo malformado
    Quando eu enviar um POST para "/api/v1/empresas" com o corpo:
      """
      {"razaoSocial":
      """
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Corpo da requisição ausente ou malformado"

  @negativo
  Cenário: Recusar paginação inválida
    Quando eu enviar um GET para "/api/v1/empresas?tamanhoPagina=0"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "O tamanho da página deve ser maior que zero e a página não pode ser negativa."

  @negativo
  Cenário: Exigir o CNPJ na busca por CNPJ
    Quando eu enviar um GET para "/api/v1/empresas/cnpj"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Parâmetro obrigatório ausente: cnpj"

  @negativo
  Cenário: Informar CNPJ inexistente
    Quando eu enviar um GET para "/api/v1/empresas/cnpj?cnpj=00000000000000"
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Empresa não encontrada com o CNPJ: 00000000000000"

  @negativo
  Esquema do Cenário: Responder 404 para empresa inexistente no <metodo>
    Quando eu enviar um <metodo> para "/api/v1/empresas/inexistente" com o corpo:
      """
      {"nomeFantasia":"X"}
      """
    Então o status da resposta deve ser 404
    E a mensagem de erro deve ser "Empresa não encontrada: inexistente"

    Exemplos:
      | metodo |
      | GET    |
      | PATCH  |
      | DELETE |
