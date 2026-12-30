import { Component, inject, input, model, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { dataIso, Notificacao } from '@dfponto/shared';
import { OpcaoVinculo, OpcoesVinculo } from './api';
import { FiltroPeriodo } from './modelos';

/** Vínculo e período usados pelas telas de ponto; por padrão, do dia 1º do mês até hoje. */
@Component({
  selector: 'dfp-filtro-periodo',
  imports: [
    ReactiveFormsModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <form class="filtro" [formGroup]="form">
      <mat-form-field class="vinculo">
        <mat-label>Vínculo</mat-label>
        <mat-select formControlName="vinculoId">
          @for (opcao of vinculos(); track opcao.id) {
            <mat-option [value]="opcao.id">{{ opcao.rotulo }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field>
        <mat-label>Período</mat-label>
        <mat-date-range-input [rangePicker]="periodo">
          <input matStartDate formControlName="dataInicio" placeholder="Início" />
          <input matEndDate formControlName="dataFim" placeholder="Fim" />
        </mat-date-range-input>
        <mat-datepicker-toggle matIconSuffix [for]="periodo" />
        <mat-date-range-picker #periodo />
        @if (maximoDias()) {
          <mat-hint>No máximo {{ maximoDias() }} dias</mat-hint>
        }
      </mat-form-field>
    </form>
  `,
  styles: `
    .filtro {
      display: flex;
      flex-wrap: wrap;
      gap: 0 16px;
    }
    .vinculo {
      min-width: 360px;
    }
  `,
})
export class FiltroPeriodoVinculo implements OnInit {
  private readonly opcoes = inject(OpcoesVinculo);
  private readonly notificacao = inject(Notificacao);

  readonly filtro = model<FiltroPeriodo>({ vinculoId: '' });
  readonly maximoDias = input<number>();
  protected readonly vinculos = signal<OpcaoVinculo[]>([]);
  protected readonly form = inject(FormBuilder).group({
    vinculoId: [''],
    dataInicio: [inicioDoMes() as Date | null],
    dataFim: [new Date() as Date | null],
  });

  constructor() {
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.emitir());
  }

  ngOnInit(): void {
    this.opcoes.carregar().subscribe({
      next: (vinculos) => this.vinculos.set(vinculos),
      error: (erro) => this.notificacao.erro(erro),
    });
    this.emitir();
  }

  private emitir(): void {
    const { vinculoId, dataInicio, dataFim } = this.form.getRawValue();
    // O range picker preenche o início antes do fim; período incompleto não é enviado.
    const completo = !dataInicio || !!dataFim;
    this.filtro.set({
      vinculoId: vinculoId ?? '',
      dataInicio: completo ? dataIso(dataInicio) : undefined,
      dataFim: completo ? dataIso(dataFim) : undefined,
    });
  }
}

function inicioDoMes(): Date {
  const hoje = new Date();
  return new Date(hoje.getFullYear(), hoje.getMonth(), 1);
}
