import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { API_URL } from '@dfponto/shared';
import { ApuracaoApi, BancoHorasApi, MarcacaoApi } from './api';
import { App } from './app';
import { ROUTES } from './app.routes';
import { diasNoPeriodo, horas } from './modelos';

describe('MFE Ponto', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: API_URL, useValue: '' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('mostra os links das três telas quando roda sozinho', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const links = [...(fixture.nativeElement as HTMLElement).querySelectorAll('a')];
    expect(links.map((a) => a.textContent?.trim())).toEqual([
      'Marcações',
      'Apuração diária',
      'Banco de horas',
    ]);
  });

  it('expõe as rotas do domínio', () => {
    expect(ROUTES.map((r) => r.path)).toEqual(['', 'marcacoes', 'apuracoes', 'banco-horas']);
  });

  it('formata minutos com sinal e conta os dias do período', () => {
    expect(horas(90)).toBe('1h30');
    expect(horas(-15)).toBe('-0h15');
    expect(horas(480, true)).toBe('+8h00');
    expect(horas(0, true)).toBe('0h00');
    expect(diasNoPeriodo('2026-12-01', '2026-12-31')).toBe(31);
    expect(diasNoPeriodo('2026-12-28', '2026-12-28')).toBe(1);
  });

  it('desconsidera marcação com justificativa', () => {
    TestBed.inject(MarcacaoApi).desconsiderar('m1', 'Batida duplicada').subscribe();
    const req = http.expectOne('/api/v1/marcacoes/m1/desconsideracao');
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ justificativa: 'Batida duplicada' });
    req.flush({});
  });

  it('lista marcações e apurações do vínculo no período', () => {
    const filtros = { vinculoId: 'v1', dataInicio: '2026-12-01', dataFim: '2026-12-28' };
    TestBed.inject(MarcacaoApi).listar(0, 10, filtros).subscribe();
    TestBed.inject(ApuracaoApi).listar(0, 10, filtros).subscribe();
    for (const url of ['/api/v1/marcacoes', '/api/v1/apuracoes']) {
      const req = http.expectOne((r) => r.url === url);
      expect(req.request.params.get('vinculoId')).toBe('v1');
      expect(req.request.params.get('dataInicio')).toBe('2026-12-01');
      expect(req.request.params.get('dataFim')).toBe('2026-12-28');
      req.flush({ conteudo: [] });
    }
  });

  it('reprocessa apurações e consulta o banco de horas', () => {
    const periodo = { vinculoId: 'v1', dataInicio: '2026-12-01', dataFim: '2026-12-28' };
    TestBed.inject(ApuracaoApi).reprocessar(periodo).subscribe();
    const reprocessamento = http.expectOne('/api/v1/apuracoes/reprocessamento');
    expect(reprocessamento.request.body).toEqual(periodo);
    reprocessamento.flush([]);

    const banco = TestBed.inject(BancoHorasApi);
    banco.extrato(periodo).subscribe();
    const extrato = http.expectOne((r) => r.url === '/api/v1/banco-horas/extrato');
    expect(extrato.request.params.get('dataFim')).toBe('2026-12-28');
    extrato.flush({});
    banco.saldo('v1').subscribe();
    http.expectOne('/api/v1/banco-horas/saldo?vinculoId=v1').flush({});
    banco.remover('l1').subscribe();
    expect(http.expectOne('/api/v1/banco-horas/lancamentos/l1').request.method).toBe('DELETE');
  });
});
