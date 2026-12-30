import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Observable, of, throwError } from 'rxjs';
import { Mock } from 'vitest';
import { Pagina } from '../api/pagina';
import { Confirmacao } from './confirmacao';
import { Notificacao } from './notificacao';
import { AcaoLinha, FonteTabela, TabelaRecurso } from './tabela-recurso';

interface Item {
  id: string;
  nome: string;
}

const pagina = (conteudo: Item[]): Pagina<Item> => ({
  conteudo,
  paginaAtual: 0,
  tamanhoPagina: 10,
  totalPaginas: 1,
  totalElementos: conteudo.length,
});

describe('TabelaRecurso', () => {
  let fixture: ComponentFixture<TabelaRecurso<Item>>;
  let fonte: {
    listar: Mock<(p: number, t: number, f?: object) => Observable<Pagina<Item>>>;
    excluir: Mock<(id: string) => Observable<void>>;
  };
  const notificacao = { sucesso: vi.fn(), erro: vi.fn() };
  const confirmacao = { perguntar: vi.fn(() => of(true)) };

  async function montar(fonteTabela: FonteTabela<Item>, acoes: AcaoLinha<Item>[] = []) {
    await TestBed.configureTestingModule({
      imports: [TabelaRecurso],
      providers: [
        provideRouter([]),
        { provide: Notificacao, useValue: notificacao },
        { provide: Confirmacao, useValue: confirmacao },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(TabelaRecurso<Item>);
    fixture.componentRef.setInput('fonte', fonteTabela);
    fixture.componentRef.setInput('colunas', [
      { chave: 'nome', titulo: 'Nome', valor: (i: Item) => i.nome },
    ]);
    fixture.componentRef.setInput('filtros', { status: 'ATIVO' });
    fixture.componentRef.setInput('nomeItem', 'cargo');
    fixture.componentRef.setInput('acoes', acoes);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  const texto = () => (fixture.nativeElement as HTMLElement).textContent ?? '';

  beforeEach(() => {
    vi.clearAllMocks();
    fonte = {
      listar: vi.fn((): Observable<Pagina<Item>> => of(pagina([{ id: '1', nome: 'Analista' }]))),
      excluir: vi.fn((): Observable<void> => of(undefined)),
    };
  });

  it('lista a primeira página com os filtros', async () => {
    await montar(fonte);
    expect(fonte.listar).toHaveBeenCalledWith(0, 10, { status: 'ATIVO' });
    expect(texto()).toContain('Analista');
  });

  it('mostra o estado vazio', async () => {
    fonte.listar.mockReturnValue(of(pagina([])));
    await montar(fonte);
    expect(texto()).toContain('Nenhum cargo encontrado');
  });

  it('mostra o erro da API com opção de tentar de novo', async () => {
    fonte.listar.mockReturnValue(throwError(() => new Error('x')));
    await montar(fonte);
    expect(texto()).toContain('Erro inesperado');
    expect(texto()).toContain('Tentar de novo');
  });

  it('exclui depois de confirmar e recarrega', async () => {
    await montar(fonte);
    const botao = fixture.nativeElement.querySelector(
      'button[aria-label="Excluir"]',
    ) as HTMLButtonElement;
    botao.click();
    expect(confirmacao.perguntar).toHaveBeenCalled();
    expect(fonte.excluir).toHaveBeenCalledWith('1');
    expect(notificacao.sucesso).toHaveBeenCalled();
    expect(fonte.listar).toHaveBeenCalledTimes(2);
  });

  it('executa as ações da linha', async () => {
    const executar = vi.fn();
    await montar(fonte, [{ icone: 'block', rotulo: 'Desligar', executar }]);
    (
      fixture.nativeElement.querySelector('button[aria-label="Desligar"]') as HTMLButtonElement
    ).click();
    expect(executar).toHaveBeenCalledWith({ id: '1', nome: 'Analista' });
  });
});
