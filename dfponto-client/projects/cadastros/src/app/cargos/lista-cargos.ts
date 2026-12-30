import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CabecalhoPagina, Coluna, TabelaRecurso } from '@dfponto/shared';
import { CargoApi } from '../api';
import { FiltroStatus } from '../filtro-status';
import { Cargo } from '../modelos';

@Component({
  selector: 'dfp-lista-cargos',
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    CabecalhoPagina,
    TabelaRecurso,
    FiltroStatus,
  ],
  template: `
    <dfp-cabecalho-pagina titulo="Cargos" descricao="Cargos com o código da CBO.">
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Novo cargo</a>
    </dfp-cabecalho-pagina>
    <dfp-filtro-status [(status)]="status" />
    <dfp-tabela-recurso [fonte]="api" [colunas]="colunas" [filtros]="filtros()" nomeItem="cargo" />
  `,
})
export class ListaCargos {
  protected readonly api = inject(CargoApi);
  protected readonly status = signal('');
  protected readonly filtros = computed(() => ({ status: this.status() }));
  protected readonly colunas: Coluna<Cargo>[] = [
    { chave: 'nome', titulo: 'Nome', valor: (c) => c.nome },
    { chave: 'cbo', titulo: 'CBO', valor: (c) => c.cbo },
    { chave: 'nivel', titulo: 'Nível', valor: (c) => c.nivel },
    { chave: 'status', titulo: 'Status', valor: (c) => c.status },
  ];
}
