import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Observable } from 'rxjs';
import { mensagemDeErro } from '../api/erro-api';
import { Filtros, Pagina } from '../api/pagina';
import { Confirmacao } from './confirmacao';
import { Notificacao } from './notificacao';

export interface Coluna<T> {
  chave: string;
  titulo: string;
  valor: (item: T) => string | number | null | undefined;
}

export interface AcaoLinha<T> {
  icone: string;
  rotulo: string;
  visivel?: (item: T) => boolean;
  executar: (item: T) => void;
}

export interface FonteTabela<T> {
  listar(paginaAtual: number, tamanhoPagina: number, filtros?: Filtros): Observable<Pagina<T>>;
  excluir?(id: string): Observable<void>;
}

/** Tabela paginada de um recurso, com edição pela rota `<id>` e exclusão opcional. */
@Component({
  selector: 'dfp-tabela-recurso',
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatTableModule,
    MatTooltipModule,
  ],
  templateUrl: './tabela-recurso.html',
  styleUrl: './tabela-recurso.scss',
})
export class TabelaRecurso<T extends { id: string }> {
  private readonly confirmacao = inject(Confirmacao);
  private readonly notificacao = inject(Notificacao);

  readonly fonte = input.required<FonteTabela<T>>();
  readonly colunas = input.required<Coluna<T>[]>();
  readonly filtros = input<Filtros>({});
  readonly editavel = input(true);
  readonly excluivel = input(true);
  readonly nomeItem = input('registro');
  readonly acoes = input<AcaoLinha<T>[]>([]);

  protected readonly pagina = signal<Pagina<T> | null>(null);
  protected readonly carregando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly paginaAtual = signal(0);
  protected readonly tamanhoPagina = signal(10);
  protected readonly colunasExibidas = computed(() => [
    ...this.colunas().map((c) => c.chave),
    'acoes',
  ]);

  constructor() {
    effect(() => {
      this.filtros();
      untracked(() => {
        this.paginaAtual.set(0);
        this.carregar();
      });
    });
  }

  carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.fonte()
      .listar(this.paginaAtual(), this.tamanhoPagina(), this.filtros())
      .subscribe({
        next: (pagina) => {
          this.pagina.set(pagina);
          this.carregando.set(false);
        },
        error: (erro) => {
          this.erro.set(mensagemDeErro(erro));
          this.carregando.set(false);
        },
      });
  }

  protected mudarPagina(evento: PageEvent): void {
    this.paginaAtual.set(evento.pageIndex);
    this.tamanhoPagina.set(evento.pageSize);
    this.carregar();
  }

  protected excluir(item: T): void {
    const excluir = this.fonte().excluir;
    if (!excluir) {
      return;
    }
    this.confirmacao
      .perguntar({
        titulo: `Excluir ${this.nomeItem()}`,
        mensagem: `Tem certeza que deseja excluir este ${this.nomeItem()}?`,
        confirmar: 'Excluir',
      })
      .subscribe((confirmado) => {
        if (!confirmado) {
          return;
        }
        excluir.call(this.fonte(), item.id).subscribe({
          next: () => {
            this.notificacao.sucesso(`${this.nomeItem()} excluído`);
            this.carregar();
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }
}
