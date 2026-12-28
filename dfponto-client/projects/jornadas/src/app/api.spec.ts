import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_URL } from '@dfponto/shared';
import { OpcaoVinculo, OpcoesVinculo } from './api';

describe('APIs do MFE Jornadas', () => {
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

  it('identifica o vínculo pelo colaborador, empresa e matrícula', () => {
    let opcoes: OpcaoVinculo[] = [];
    TestBed.inject(OpcoesVinculo)
      .carregar()
      .subscribe((o) => (opcoes = o));

    http
      .expectOne((r) => r.url === '/api/v1/vinculos')
      .flush({
        conteudo: [
          { id: 'v1', matricula: '001', trabalhadorId: 't1', empresaId: 'e1', status: 'ATIVO' },
          { id: 'v2', matricula: '001', trabalhadorId: 't1', empresaId: 'e2', status: 'DESLIGADO' },
        ],
      });
    const colaboradores = http.expectOne((r) => r.url === '/api/v1/colaboradores');
    expect(colaboradores.request.params.get('pagina')).toBe('0');
    expect(colaboradores.request.params.get('tamanho')).toBe('100');
    colaboradores.flush({ conteudo: [{ id: 't1', nome: 'Ana' }], totalConteudo: 1 });
    http
      .expectOne((r) => r.url === '/api/v1/empresas')
      .flush({
        conteudo: [
          { id: 'e1', razaoSocial: 'Alfa Ltda', nomeFantasia: 'Alfa' },
          { id: 'e2', razaoSocial: 'Beta Ltda' },
        ],
      });

    expect(opcoes).toEqual([
      { id: 'v1', status: 'ATIVO', rotulo: 'Ana · Alfa · Matrícula 001' },
      { id: 'v2', status: 'DESLIGADO', rotulo: 'Ana · Beta Ltda · Matrícula 001' },
    ]);
  });
});
