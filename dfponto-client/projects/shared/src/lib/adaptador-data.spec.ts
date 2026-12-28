import { TestBed } from '@angular/core/testing';
import { MAT_DATE_LOCALE } from '@angular/material/core';
import { AdaptadorDataBr } from './adaptador-data';

describe('AdaptadorDataBr', () => {
  let adaptador: AdaptadorDataBr;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [AdaptadorDataBr, { provide: MAT_DATE_LOCALE, useValue: 'pt-BR' }],
    });
    adaptador = TestBed.inject(AdaptadorDataBr);
  });

  it('lê dia antes do mês', () => {
    expect(adaptador.parse('05/04/2026')).toEqual(new Date(2026, 3, 5));
    expect(adaptador.parse(' 5/4/2026 ')).toEqual(new Date(2026, 3, 5));
  });

  it('recusa datas que não existem', () => {
    const data = adaptador.parse('31/02/2026');
    expect(data && adaptador.isValid(data)).toBe(false);
  });

  it('deixa vazio como nulo', () => {
    expect(adaptador.parse('')).toBeNull();
  });
});
