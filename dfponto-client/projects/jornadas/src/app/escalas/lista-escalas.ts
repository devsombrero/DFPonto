import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CabecalhoPagina, Coluna, dataLocal, TabelaRecurso } from '@dfponto/shared';
import { forkJoin } from 'rxjs';
import { EscalaApi, JornadaApi, VinculoApi } from '../api';
import { Escala } from '../modelos';

@Component({
  selector: 'dfp-lista-escalas',
  imports: [RouterLink, MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso],
  providers: [DatePipe],
  template: `
    <dfp-cabecalho-pagina
      titulo="Escalas"
      descricao="Qual jornada cada vínculo segue, e a partir de quando."
    >
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Nova escala</a>
    </dfp-cabecalho-pagina>
    <dfp-tabela-recurso [fonte]="api" [colunas]="colunas()" nomeItem="escala" />
  `,
})
export class ListaEscalas {
  protected readonly api = inject(EscalaApi);
  private readonly datas = inject(DatePipe);
  private readonly nomes = signal<Record<string, string>>({});

  protected readonly colunas = computed<Coluna<Escala>[]>(() => {
    const nomes = this.nomes();
    const data = (iso?: string) => this.datas.transform(dataLocal(iso), 'dd/MM/yyyy');
    return [
      { chave: 'vinculo', titulo: 'Vínculo', valor: (e) => nomes[e.vinculoId] ?? e.vinculoId },
      { chave: 'jornada', titulo: 'Jornada', valor: (e) => nomes[e.jornadaId] ?? e.jornadaId },
      { chave: 'inicio', titulo: 'Início', valor: (e) => data(e.dataInicio) },
      { chave: 'fim', titulo: 'Fim', valor: (e) => data(e.dataFim) ?? 'Sem data de fim' },
    ];
  });

  constructor() {
    forkJoin([inject(VinculoApi).listar(0, 100), inject(JornadaApi).listar(0, 100)]).subscribe({
      next: ([vinculos, jornadas]) =>
        this.nomes.set(
          Object.fromEntries([
            ...vinculos.conteudo.map((v) => [v.id, `Matrícula ${v.matricula}`]),
            ...jornadas.conteudo.map((j) => [j.id, j.descricao]),
          ]),
        ),
      error: () => this.nomes.set({}),
    });
  }
}
