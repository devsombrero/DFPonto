import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideNativeDateAdapter } from '@angular/material/core';
import { provideRouter } from '@angular/router';
import { API_URL } from '@dfponto/shared';
import { AfastamentoApi, FeriasApi } from './api';
import { App } from './app';
import { ROUTES } from './app.routes';
import { FormularioAfastamento } from './afastamentos/formulario-afastamento';
import { FormularioFerias } from './ferias/formulario-ferias';
import { diasEntre } from './modelos';

describe('MFE Ausências', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        provideNativeDateAdapter(),
        { provide: API_URL, useValue: '' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  /** OpcoesVinculo busca vínculos, colaboradores e empresas ao abrir os formulários. */
  function responderVinculos(): void {
    http
      .match((r) => /\/api\/v1\/(vinculos|colaboradores|empresas)$/.test(r.url))
      .forEach((r) => r.flush({ conteudo: [], totalElementos: 0 }));
  }

  it('mostra os links das duas telas quando roda sozinho', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const links = [...(fixture.nativeElement as HTMLElement).querySelectorAll('a')];
    expect(links.map((a) => a.textContent?.trim())).toEqual(['Afastamentos', 'Férias']);
  });

  it('expõe as rotas do domínio', () => {
    expect(ROUTES.map((r) => r.path)).toEqual([
      '',
      'afastamentos',
      'afastamentos/novo',
      'afastamentos/:id',
      'ferias',
      'ferias/novo',
      'ferias/:id',
    ]);
  });

  it('conta os dias corridos com as duas pontas', () => {
    expect(diasEntre(new Date(2026, 11, 1), new Date(2026, 11, 15))).toBe(15);
    expect(diasEntre(new Date(2026, 2, 1), new Date(2026, 2, 31))).toBe(31);
  });

  it('cancela afastamentos e férias com motivo', () => {
    TestBed.inject(AfastamentoApi).cancelar('a1', 'Lançado errado').subscribe();
    TestBed.inject(FeriasApi).cancelar('f1', 'Remarcadas').subscribe();
    const afastamento = http.expectOne('/api/v1/afastamentos/a1/cancelamento');
    expect(afastamento.request.method).toBe('PATCH');
    expect(afastamento.request.body).toEqual({ motivo: 'Lançado errado' });
    afastamento.flush({});
    expect(http.expectOne('/api/v1/ferias/f1/cancelamento').request.body).toEqual({
      motivo: 'Remarcadas',
    });
  });

  it('não envia atestado médico acima de 15 dias', async () => {
    const fixture = TestBed.createComponent(FormularioAfastamento);
    await fixture.whenStable();
    responderVinculos();
    const form = (fixture.componentInstance as unknown as { form: FormularioAfastamento['form'] })
      .form;
    form.setValue({
      vinculoId: 'v1',
      tipo: 'ATESTADO_MEDICO',
      cid: 'J11',
      dataInicio: new Date(2026, 11, 1),
      dataFim: new Date(2026, 11, 16),
      observacao: '',
    });
    (fixture.componentInstance as unknown as { salvar(): void }).salvar();
    expect(form.controls.dataFim.hasError('fim')).toBe(true);
    http.expectNone('/api/v1/afastamentos');
  });

  it('não envia férias com dias e abono somando mais de 30', async () => {
    const fixture = TestBed.createComponent(FormularioFerias);
    await fixture.whenStable();
    responderVinculos();
    const form = (fixture.componentInstance as unknown as { form: FormularioFerias['form'] }).form;
    form.setValue({
      vinculoId: 'v1',
      periodoAquisitivoInicio: new Date(2025, 0, 1),
      dataInicio: new Date(2026, 1, 1),
      dias: 25,
      diasAbono: 10,
      observacao: '',
    });
    (fixture.componentInstance as unknown as { salvar(): void }).salvar();
    expect(form.controls.diasAbono.hasError('abono')).toBe(true);
    http.expectNone('/api/v1/ferias');
  });
});
