import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { DOMINIOS } from './navegacao';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('mostra no menu os quatro domínios e as doze telas', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const html = fixture.nativeElement as HTMLElement;

    const titulos = [...html.querySelectorAll('[matSubheader]')].map((h) => h.textContent?.trim());
    expect(titulos).toEqual(['Cadastros', 'Jornadas', 'Ponto', 'Ausências']);
    expect(html.querySelectorAll('a[mat-list-item]').length).toBe(12);
  });

  it('aponta cada item do menu para a rota do seu MFE', () => {
    for (const dominio of DOMINIOS) {
      for (const item of dominio.itens) {
        expect(item.rota.startsWith(`/${dominio.remoto}/`)).toBe(true);
      }
    }
  });
});
