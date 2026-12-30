import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CabecalhoPagina, Coluna, TabelaRecurso } from '@dfponto/shared';
import { JornadaApi } from '../api';
import { DIAS, horas, Jornada } from '../modelos';

@Component({
  selector: 'dfp-lista-jornadas',
  imports: [RouterLink, MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso],
  template: `
    <dfp-cabecalho-pagina titulo="Jornadas" descricao="Jornadas padrão da semana, dia a dia.">
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Nova jornada</a>
    </dfp-cabecalho-pagina>
    <dfp-tabela-recurso [fonte]="api" [colunas]="colunas" nomeItem="jornada" />
  `,
})
export class ListaJornadas {
  protected readonly api = inject(JornadaApi);
  protected readonly colunas: Coluna<Jornada>[] = [
    { chave: 'descricao', titulo: 'Descrição', valor: (j) => j.descricao },
    { chave: 'carga', titulo: 'Carga semanal', valor: (j) => horas(j.cargaSemanalMinutos) },
    { chave: 'folgas', titulo: 'Folgas', valor: (j) => folgas(j) },
    { chave: 'tolerancia', titulo: 'Tolerância', valor: (j) => `${j.toleranciaMinutos} min` },
  ];
}

export function folgas(jornada: Jornada): string {
  return DIAS.filter(({ dia }) => jornada.dias?.find((d) => d.diaSemana === dia)?.folga)
    .map(({ rotulo }) => rotulo)
    .join(', ');
}
