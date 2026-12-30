import { dataIso, dataLocal, semVazios } from './formulario';

describe('semVazios', () => {
  it('remove textos vazios, nulos e objetos que ficaram vazios', () => {
    expect(
      semVazios({
        nome: ' Ana ',
        apelido: '',
        idade: 0,
        ativo: false,
        rg: { numero: '', uf: null },
        filiacao: { mae: 'Maria', pai: undefined },
      }),
    ).toEqual({ nome: 'Ana', idade: 0, ativo: false, filiacao: { mae: 'Maria' } });
  });

  it('mantém datas e percorre listas', () => {
    const data = new Date(2026, 0, 1);
    expect(semVazios({ data, itens: [{ a: '', b: 'x' }] })).toEqual({ data, itens: [{ b: 'x' }] });
  });
});

describe('datas', () => {
  it('converte Date para yyyy-MM-dd sem fuso', () => {
    expect(dataIso(new Date(2026, 1, 3))).toBe('2026-02-03');
    expect(dataIso('2026-02-03T10:00:00')).toBe('2026-02-03');
    expect(dataIso(null)).toBeUndefined();
  });

  it('converte yyyy-MM-dd para Date local', () => {
    const data = dataLocal('2026-12-31');
    expect([data?.getFullYear(), data?.getMonth(), data?.getDate()]).toEqual([2026, 11, 31]);
    expect(dataLocal(undefined)).toBeNull();
  });
});
