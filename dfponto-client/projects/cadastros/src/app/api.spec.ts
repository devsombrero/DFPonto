import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_URL } from '@dfponto/shared';
import { ColaboradorApi, EmpresaApi, VinculoApi } from './api';
import { exigeDataFim } from './modelos';

describe('APIs do MFE Cadastros', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: API_URL, useValue: '' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('empresas usam a paginação padrão do gateway', () => {
    TestBed.inject(EmpresaApi).listar(1, 20).subscribe();
    const req = http.expectOne((r) => r.url === '/api/v1/empresas');
    expect(req.request.params.get('paginaAtual')).toBe('1');
    expect(req.request.params.get('tamanhoPagina')).toBe('20');
    req.flush({ conteudo: [] });
  });

  it('colaboradores paginam com pagina e tamanho', () => {
    let pagina: object | undefined;
    TestBed.inject(ColaboradorApi)
      .listar(2, 10, { nome: 'Ana', cpf: '' })
      .subscribe((p) => (pagina = p));
    const req = http.expectOne((r) => r.url === '/api/v1/colaboradores');
    expect(req.request.params.get('pagina')).toBe('2');
    expect(req.request.params.get('tamanho')).toBe('10');
    expect(req.request.params.get('nome')).toBe('Ana');
    expect(req.request.params.has('cpf')).toBe(false);
    expect(req.request.params.has('paginaAtual')).toBe(false);
    req.flush({
      conteudo: [],
      paginaAtual: 2,
      totalPaginas: 4,
      totalConteudo: 35,
      tamanhoElementos: 0,
    });
    expect(pagina).toEqual({
      conteudo: [],
      paginaAtual: 2,
      tamanhoPagina: 10,
      totalPaginas: 4,
      totalElementos: 35,
    });
  });

  it('colaboradores gravam cada etapa do cadastro', () => {
    const api = TestBed.inject(ColaboradorApi);
    api.iniciarCadastro().subscribe();
    http.expectOne({ method: 'POST', url: '/api/v1/colaboradores' }).flush({ cadastroId: 'c1' });
    api.registrarEtapa('contatos', { cadastroId: 'c1', contatos: {} }).subscribe();
    const req = http.expectOne({ method: 'PATCH', url: '/api/v1/colaboradores/contatos' });
    expect(req.request.body).toEqual({ cadastroId: 'c1', contatos: {} });
    req.flush({});
  });

  it('vínculos são desligados pelo endpoint próprio', () => {
    TestBed.inject(VinculoApi)
      .desligar('v1', { dataDemissao: '2026-12-01', motivoDesligamento: 'Pedido' })
      .subscribe();
    const req = http.expectOne({ method: 'PATCH', url: '/api/v1/vinculos/v1/desligamento' });
    expect(req.request.body.dataDemissao).toBe('2026-12-01');
    req.flush({});
  });

  it('contratos de prazo determinado e de experiência exigem data de fim', () => {
    expect(exigeDataFim('DETERMINADO')).toBe(true);
    expect(exigeDataFim('EXPERIENCIA')).toBe(true);
    expect(exigeDataFim('INDETERMINADO')).toBe(false);
  });
});
