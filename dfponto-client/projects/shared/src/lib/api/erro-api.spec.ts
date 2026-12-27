import { HttpErrorResponse } from '@angular/common/http';
import { mensagemDeErro } from './erro-api';

describe('mensagemDeErro', () => {
  const erro = (status: number, error: unknown) => new HttpErrorResponse({ status, error });

  it('usa os detalhes de validação quando existem', () => {
    const resposta = erro(400, {
      mensagem: 'Dados inválidos',
      detalhes: ['cnpj: CNPJ inválido', 'email: E-mail inválido'],
    });
    expect(mensagemDeErro(resposta)).toBe('cnpj: CNPJ inválido; email: E-mail inválido');
  });

  it('usa a mensagem da regra de negócio', () => {
    expect(mensagemDeErro(erro(422, { mensagem: 'Já existe empresa com o CNPJ' }))).toBe(
      'Já existe empresa com o CNPJ',
    );
  });

  it('avisa quando o gateway não responde', () => {
    expect(mensagemDeErro(erro(0, null))).toContain('gateway');
  });

  it('cai no status quando não há corpo de erro', () => {
    expect(mensagemDeErro(erro(502, null))).toBe('Erro 502 ao chamar a API');
  });

  it('trata erros que não vieram do HTTP', () => {
    expect(mensagemDeErro(new Error('x'))).toBe('Erro inesperado');
  });
});
