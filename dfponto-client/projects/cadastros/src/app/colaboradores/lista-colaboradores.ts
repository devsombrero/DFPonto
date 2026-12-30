import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { CabecalhoPagina, Coluna, Filtros, TabelaRecurso } from '@dfponto/shared';
import { ColaboradorApi } from '../api';
import { Colaborador } from '../modelos';

@Component({
  selector: 'dfp-lista-colaboradores',
  imports: [
    FormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    CabecalhoPagina,
    TabelaRecurso,
  ],
  template: `
    <dfp-cabecalho-pagina titulo="Colaboradores" descricao="Pessoas cadastradas no msTrabalhador.">
      <a mat-flat-button routerLink="novo"><mat-icon>person_add</mat-icon> Novo colaborador</a>
    </dfp-cabecalho-pagina>
    <form class="filtros" (ngSubmit)="buscar()">
      <mat-form-field subscriptSizing="dynamic">
        <mat-label>Nome</mat-label>
        <input matInput name="nome" [(ngModel)]="nome" />
      </mat-form-field>
      <mat-form-field subscriptSizing="dynamic">
        <mat-label>CPF</mat-label>
        <input matInput name="cpf" inputmode="numeric" [(ngModel)]="cpf" />
      </mat-form-field>
      <button mat-stroked-button type="submit"><mat-icon>search</mat-icon> Buscar</button>
    </form>
    <dfp-tabela-recurso
      [fonte]="api"
      [colunas]="colunas"
      [filtros]="filtros()"
      nomeItem="colaborador"
    />
  `,
  styles: `
    .filtros {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 12px;
      margin-bottom: 16px;
    }
  `,
})
export class ListaColaboradores {
  protected readonly api = inject(ColaboradorApi);
  protected nome = '';
  protected cpf = '';
  protected readonly filtros = signal<Filtros>({});
  protected readonly colunas: Coluna<Colaborador>[] = [
    { chave: 'nome', titulo: 'Nome', valor: (c) => c.nomeSocial || c.nome },
    { chave: 'cpf', titulo: 'CPF', valor: (c) => formatarCpf(c.cpf?.cpf) },
    {
      chave: 'email',
      titulo: 'E-mail',
      valor: (c) => c.contatos?.emailCorporativo || c.contatos?.emailPessoal,
    },
    { chave: 'status', titulo: 'Status', valor: (c) => c.status },
  ];

  protected buscar(): void {
    this.filtros.set({ nome: this.nome.trim(), cpf: this.cpf.trim() });
  }
}

export function formatarCpf(cpf: string | undefined): string | undefined {
  return cpf?.replace(/^(\d{3})(\d{3})(\d{3})(\d{2})$/, '$1.$2.$3-$4');
}
