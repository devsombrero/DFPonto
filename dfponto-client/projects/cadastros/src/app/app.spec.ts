import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { ROUTES } from './app.routes';

describe('App do MFE Cadastros', () => {
  it('mostra os links das cinco telas quando roda sozinho', async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const links = [...(fixture.nativeElement as HTMLElement).querySelectorAll('a')].map((a) =>
      a.textContent?.trim(),
    );
    expect(links).toEqual(['Empresas', 'Cargos', 'Departamentos', 'Colaboradores', 'Vínculos']);
  });

  it('expõe listagem, cadastro e edição de cada recurso', () => {
    const recursos = ROUTES.filter((r) => r.children).map((r) => [
      r.path,
      r.children?.map((c) => c.path),
    ]);
    expect(recursos).toEqual([
      ['empresas', ['', 'novo', ':id']],
      ['cargos', ['', 'novo', ':id']],
      ['departamentos', ['', 'novo', ':id']],
      ['colaboradores', ['', 'novo', ':id']],
      ['vinculos', ['', 'novo', ':id']],
    ]);
  });
});
