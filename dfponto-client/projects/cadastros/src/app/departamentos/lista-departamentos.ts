import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CabecalhoPagina, Coluna, TabelaRecurso } from '@dfponto/shared';
import { DepartamentoApi } from '../api';
import { FiltroStatus } from '../filtro-status';
import { Departamento } from '../modelos';

@Component({
  selector: 'dfp-lista-departamentos',
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    CabecalhoPagina,
    TabelaRecurso,
    FiltroStatus,
  ],
  template: `
    <dfp-cabecalho-pagina titulo="Departamentos" descricao="Áreas e centros de custo.">
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Novo departamento</a>
    </dfp-cabecalho-pagina>
    <dfp-filtro-status [(status)]="status" />
    <dfp-tabela-recurso
      [fonte]="api"
      [colunas]="colunas"
      [filtros]="filtros()"
      nomeItem="departamento"
    />
  `,
})
export class ListaDepartamentos {
  protected readonly api = inject(DepartamentoApi);
  protected readonly status = signal('');
  protected readonly filtros = computed(() => ({ status: this.status() }));
  protected readonly colunas: Coluna<Departamento>[] = [
    { chave: 'codigo', titulo: 'Código', valor: (d) => d.codigo },
    { chave: 'nome', titulo: 'Nome', valor: (d) => d.nome },
    { chave: 'centroCusto', titulo: 'Centro de custo', valor: (d) => d.centroCusto },
    { chave: 'status', titulo: 'Status', valor: (d) => d.status },
  ];
}
