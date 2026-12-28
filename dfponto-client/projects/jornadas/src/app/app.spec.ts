import { TestBed } from '@angular/core/testing';
import { FormControl, FormGroup } from '@angular/forms';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { ROUTES } from './app.routes';
import { validarDia } from './jornadas/formulario-jornada';
import { folgas } from './jornadas/lista-jornadas';
import { horas, Jornada } from './modelos';

function dia(valor: object) {
  const completo = {
    folga: false,
    entrada: '08:00',
    saidaIntervalo: '12:00',
    retornoIntervalo: '13:00',
    saida: '17:00',
    ...valor,
  };
  const controles = Object.entries(completo).map(([k, v]) => [k, new FormControl(v)]);
  return validarDia(new FormGroup(Object.fromEntries(controles)));
}

describe('MFE Jornadas', () => {
  it('mostra os links das duas telas quando roda sozinho', async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const links = [...(fixture.nativeElement as HTMLElement).querySelectorAll('a')];
    expect(links.map((a) => a.textContent?.trim())).toEqual(['Jornadas', 'Escalas']);
  });

  it('expõe listagem, cadastro e edição de jornada e escala', () => {
    const recursos = ROUTES.filter((r) => r.children).map((r) => [
      r.path,
      r.children?.map((c) => c.path),
    ]);
    expect(recursos).toEqual([
      ['jornadas', ['', 'novo', ':id']],
      ['escalas', ['', 'novo', ':id']],
    ]);
  });

  it('formata minutos em horas', () => {
    expect(horas(2640)).toBe('44h00');
    expect(horas(525)).toBe('8h45');
    expect(horas(undefined)).toBeUndefined();
  });

  it('lista as folgas na ordem da semana', () => {
    const jornada = {
      dias: [
        { diaSemana: 'SUNDAY', folga: true },
        { diaSemana: 'MONDAY', folga: false },
        { diaSemana: 'SATURDAY', folga: true },
      ],
    } as Jornada;
    expect(folgas(jornada)).toBe('Sábado, Domingo');
  });

  it('valida os horários de um dia de trabalho', () => {
    expect(dia({})).toBeNull();
    expect(dia({ folga: true, entrada: '', saida: '' })).toBeNull();
    expect(dia({ saida: '' })).toEqual({ horario: true });
    expect(dia({ retornoIntervalo: '' })).toEqual({ intervalo: true });
    expect(dia({ saidaIntervalo: '', retornoIntervalo: '' })).toBeNull();
  });
});
