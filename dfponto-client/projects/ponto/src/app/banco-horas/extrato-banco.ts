import { DatePipe } from '@angular/common';
import { Component, effect, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import {
  CabecalhoPagina,
  Confirmacao,
  dataLocal,
  mensagemDeErro,
  Notificacao,
} from '@dfponto/shared';
import { BancoHorasApi } from '../api';
import { FiltroPeriodoVinculo } from '../filtro-periodo';
import { Extrato, FiltroPeriodo, horas, Lancamento } from '../modelos';
import { DadosLancamento, DialogoLancamento } from './dialogo-lancamento';

@Component({
  selector: 'dfp-extrato-banco',
  imports: [
    DatePipe,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatTableModule,
    CabecalhoPagina,
    FiltroPeriodoVinculo,
  ],
  template: `
    <dfp-cabecalho-pagina
      titulo="Banco de horas"
      descricao="Lançamentos automáticos vêm da apuração diária; os manuais são ajuste, compensação ou pagamento."
    >
      <button mat-flat-button [disabled]="!filtro().vinculoId" (click)="lancar()">
        <mat-icon>add</mat-icon> Novo lançamento
      </button>
    </dfp-cabecalho-pagina>
    <dfp-filtro-periodo [(filtro)]="filtro" />

    @if (!filtro().vinculoId) {
      <p>Escolha um vínculo para ver o extrato.</p>
    } @else if (erro()) {
      <p class="erro">{{ erro() }}</p>
    } @else if (extrato(); as extrato) {
      <div class="saldos">
        <mat-card appearance="outlined"
          ><mat-card-content
            >Saldo atual <strong>{{ horas(saldoAtual(), true) }}</strong></mat-card-content
          ></mat-card
        >
        <mat-card appearance="outlined"
          ><mat-card-content
            >Saldo anterior
            <strong>{{ horas(extrato.saldoAnterior, true) }}</strong></mat-card-content
          ></mat-card
        >
        <mat-card appearance="outlined"
          ><mat-card-content
            >Saldo no fim do período
            <strong>{{ horas(extrato.saldoFinal, true) }}</strong></mat-card-content
          ></mat-card
        >
      </div>
      @if (extrato.lancamentos.length) {
        <table mat-table [dataSource]="extrato.lancamentos">
          <ng-container matColumnDef="data">
            <th mat-header-cell *matHeaderCellDef>Data</th>
            <td mat-cell *matCellDef="let item">
              {{ dataLocal(item.lancamento.data) | date: 'dd/MM/yyyy' }}
            </td>
          </ng-container>
          <ng-container matColumnDef="tipo">
            <th mat-header-cell *matHeaderCellDef>Tipo</th>
            <td mat-cell *matCellDef="let item">
              {{ item.lancamento.tipo }} ({{ item.lancamento.origem }})
            </td>
          </ng-container>
          <ng-container matColumnDef="minutos">
            <th mat-header-cell *matHeaderCellDef>Valor</th>
            <td mat-cell *matCellDef="let item">{{ horas(item.lancamento.minutos, true) }}</td>
          </ng-container>
          <ng-container matColumnDef="saldo">
            <th mat-header-cell *matHeaderCellDef>Saldo</th>
            <td mat-cell *matCellDef="let item">{{ horas(item.saldoAcumulado, true) }}</td>
          </ng-container>
          <ng-container matColumnDef="justificativa">
            <th mat-header-cell *matHeaderCellDef>Justificativa</th>
            <td mat-cell *matCellDef="let item">{{ item.lancamento.justificativa }}</td>
          </ng-container>
          <ng-container matColumnDef="acoes">
            <th mat-header-cell *matHeaderCellDef></th>
            <td mat-cell *matCellDef="let item">
              @if (item.lancamento.origem === 'MANUAL') {
                <button
                  mat-icon-button
                  aria-label="Remover lançamento"
                  (click)="remover(item.lancamento)"
                >
                  <mat-icon>delete</mat-icon>
                </button>
              }
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="colunas"></tr>
          <tr mat-row *matRowDef="let row; columns: colunas"></tr>
        </table>
      } @else {
        <p>Nenhum lançamento no período.</p>
      }
    }
  `,
  styles: `
    .saldos {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
      margin-bottom: 16px;
    }
    .erro {
      color: var(--mat-sys-error);
    }
  `,
})
export class ExtratoBanco {
  private readonly api = inject(BancoHorasApi);
  private readonly dialogo = inject(MatDialog);
  private readonly confirmacao = inject(Confirmacao);
  private readonly notificacao = inject(Notificacao);

  protected readonly horas = horas;
  protected readonly dataLocal = dataLocal;
  protected readonly colunas = ['data', 'tipo', 'minutos', 'saldo', 'justificativa', 'acoes'];
  protected readonly filtro = signal<FiltroPeriodo>({ vinculoId: '' });
  protected readonly extrato = signal<Extrato | null>(null);
  protected readonly saldoAtual = signal<number | null>(null);
  protected readonly erro = signal<string | null>(null);

  constructor() {
    effect(() => this.carregar(this.filtro()));
  }

  private carregar({ vinculoId, dataInicio, dataFim }: FiltroPeriodo): void {
    this.extrato.set(null);
    this.erro.set(null);
    if (!vinculoId) {
      return;
    }
    if (!dataInicio || !dataFim) {
      this.erro.set('Escolha o início e o fim do período.');
      return;
    }
    this.api.extrato({ vinculoId, dataInicio, dataFim }).subscribe({
      next: (extrato) => this.extrato.set(extrato),
      error: (erro) => this.erro.set(mensagemDeErro(erro)),
    });
    this.api.saldo(vinculoId).subscribe({
      next: (saldo) => this.saldoAtual.set(saldo.saldoMinutos),
      error: () => this.saldoAtual.set(null),
    });
  }

  protected lancar(): void {
    const vinculoId = this.filtro().vinculoId;
    this.dialogo
      .open<DialogoLancamento, unknown, DadosLancamento>(DialogoLancamento, { width: '520px' })
      .afterClosed()
      .subscribe((dados) => {
        if (!dados) {
          return;
        }
        this.api.lancar({ vinculoId, ...dados }).subscribe({
          next: () => {
            this.notificacao.sucesso('Lançamento registrado');
            this.carregar(this.filtro());
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }

  protected remover(lancamento: Lancamento): void {
    this.confirmacao
      .perguntar({
        titulo: 'Remover lançamento',
        mensagem: `Remover o ${lancamento.tipo.toLowerCase()} de ${horas(lancamento.minutos, true)}?`,
        confirmar: 'Remover',
      })
      .subscribe((confirmado) => {
        if (!confirmado) {
          return;
        }
        this.api.remover(lancamento.id).subscribe({
          next: () => {
            this.notificacao.sucesso('Lançamento removido');
            this.carregar(this.filtro());
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }
}
