import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import {
  CabecalhoPagina,
  Coluna,
  Confirmacao,
  dataLocal,
  Notificacao,
  TabelaRecurso,
} from '@dfponto/shared';
import { ApuracaoApi } from '../api';
import { FiltroPeriodoVinculo } from '../filtro-periodo';
import { Apuracao, diasNoPeriodo, FiltroPeriodo, horas } from '../modelos';

export const MAXIMO_DIAS_REPROCESSAMENTO = 62;

@Component({
  selector: 'dfp-lista-apuracoes',
  imports: [MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso, FiltroPeriodoVinculo],
  providers: [DatePipe],
  template: `
    <dfp-cabecalho-pagina
      titulo="Apuração diária"
      descricao="Calculada sozinha a cada batida, escala, afastamento ou férias."
    >
      <button mat-flat-button [disabled]="!podeReprocessar()" (click)="reprocessar()">
        <mat-icon>refresh</mat-icon> Reprocessar período
      </button>
    </dfp-cabecalho-pagina>
    <dfp-filtro-periodo [(filtro)]="filtro" [maximoDias]="maximoDias" />
    @if (filtro().vinculoId) {
      <dfp-tabela-recurso
        [fonte]="api"
        [colunas]="colunas"
        [filtros]="{ ...filtro() }"
        [editavel]="false"
        [excluivel]="false"
        nomeItem="apuração"
      />
    } @else {
      <p>Escolha um vínculo para ver as apurações.</p>
    }
  `,
})
export class ListaApuracoes {
  protected readonly api = inject(ApuracaoApi);
  private readonly confirmacao = inject(Confirmacao);
  private readonly notificacao = inject(Notificacao);
  private readonly datas = inject(DatePipe);
  private readonly tabela = viewChild(TabelaRecurso<Apuracao>);

  protected readonly maximoDias = MAXIMO_DIAS_REPROCESSAMENTO;
  protected readonly filtro = signal<FiltroPeriodo>({ vinculoId: '' });
  protected readonly podeReprocessar = computed(() => {
    const { vinculoId, dataInicio, dataFim } = this.filtro();
    if (!vinculoId || !dataInicio || !dataFim) {
      return false;
    }
    const dias = diasNoPeriodo(dataInicio, dataFim);
    return dias >= 1 && dias <= MAXIMO_DIAS_REPROCESSAMENTO;
  });
  protected readonly colunas: Coluna<Apuracao>[] = [
    {
      chave: 'data',
      titulo: 'Data',
      valor: (a) => this.datas.transform(dataLocal(a.data), 'EEE dd/MM/yyyy'),
    },
    { chave: 'situacao', titulo: 'Situação', valor: (a) => a.situacao },
    {
      chave: 'marcacoes',
      titulo: 'Batidas',
      valor: (a) => a.marcacoes.map((m) => m.slice(0, 5)).join(' · '),
    },
    { chave: 'previsto', titulo: 'Previsto', valor: (a) => horas(a.minutosPrevistos) },
    { chave: 'trabalhado', titulo: 'Trabalhado', valor: (a) => horas(a.minutosTrabalhados) },
    { chave: 'extras', titulo: 'Extras', valor: (a) => horas(a.minutosExtras) },
    { chave: 'atraso', titulo: 'Atraso', valor: (a) => horas(a.minutosAtraso) },
    { chave: 'saldo', titulo: 'Saldo', valor: (a) => horas(a.saldoMinutos, true) },
    {
      chave: 'inconsistente',
      titulo: 'Inconsistência',
      valor: (a) => (a.inconsistente ? 'Batidas ímpares' : ''),
    },
  ];

  protected reprocessar(): void {
    const { vinculoId, dataInicio, dataFim } = this.filtro();
    if (!this.podeReprocessar() || !dataInicio || !dataFim) {
      return;
    }
    this.confirmacao
      .perguntar({
        titulo: 'Reprocessar período',
        mensagem: `Recalcular ${diasNoPeriodo(dataInicio, dataFim)} dia(s)? O banco de horas é atualizado pelos novos saldos.`,
        confirmar: 'Reprocessar',
      })
      .subscribe((confirmado) => {
        if (!confirmado) {
          return;
        }
        this.api.reprocessar({ vinculoId, dataInicio, dataFim }).subscribe({
          next: (apuracoes) => {
            this.notificacao.sucesso(`${apuracoes.length} dia(s) reprocessado(s)`);
            this.tabela()?.carregar();
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }
}
