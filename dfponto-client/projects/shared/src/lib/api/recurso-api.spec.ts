import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Injectable } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { API_URL } from './api-config';
import { RecursoApi } from './recurso-api';

interface Cargo {
  id: string;
  nome: string;
}

@Injectable({ providedIn: 'root' })
class CargoApi extends RecursoApi<Cargo> {
  constructor() {
    super('cargos');
  }
}

describe('RecursoApi', () => {
  let api: CargoApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: API_URL, useValue: 'http://gateway' },
      ],
    });
    api = TestBed.inject(CargoApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lista com paginação e ignora filtros vazios', () => {
    api.listar(2, 20, { nome: 'Analista', status: '', cbo: null }).subscribe();
    const req = http.expectOne((r) => r.url === 'http://gateway/api/v1/cargos');
    expect(req.request.params.keys()).toEqual(['nome', 'paginaAtual', 'tamanhoPagina']);
    expect(req.request.params.get('paginaAtual')).toBe('2');
    req.flush({
      conteudo: [],
      paginaAtual: 2,
      tamanhoPagina: 20,
      totalPaginas: 0,
      totalElementos: 0,
    });
  });

  it('usa os verbos REST de cada operação', () => {
    api.buscar('1').subscribe();
    api.cadastrar({ nome: 'Analista' }).subscribe();
    api.atualizar('1', { nome: 'Gerente' }).subscribe();
    api.excluir('1').subscribe();

    expect(
      http.expectOne({ method: 'GET', url: 'http://gateway/api/v1/cargos/1' }).request.method,
    ).toBe('GET');
    const post = http.expectOne({ method: 'POST', url: 'http://gateway/api/v1/cargos' });
    expect(post.request.body).toEqual({ nome: 'Analista' });
    expect(
      http.expectOne({ method: 'PATCH', url: 'http://gateway/api/v1/cargos/1' }).request.body,
    ).toEqual({ nome: 'Gerente' });
    http.expectOne({ method: 'DELETE', url: 'http://gateway/api/v1/cargos/1' });
  });
});
