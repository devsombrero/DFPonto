import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { dataIso } from '@dfponto/shared';
import { NovoLancamento, TipoLancamento } from '../modelos';

export type DadosLancamento = Omit<NovoLancamento, 'vinculoId'>;

/** AJUSTE aceita minutos com sinal; COMPENSACAO e PAGAMENTO são positivos e debitam o saldo. */
@Component({
  selector: 'dfp-dialogo-lancamento',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatDatepickerModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <h2 mat-dialog-title>Novo lançamento manual</h2>
    <form [formGroup]="form" (ngSubmit)="confirmar()">
      <mat-dialog-content class="campos">
        <mat-form-field>
          <mat-label>Tipo</mat-label>
          <mat-select formControlName="tipo">
            <mat-option value="AJUSTE">Ajuste</mat-option>
            <mat-option value="COMPENSACAO">Compensação</mat-option>
            <mat-option value="PAGAMENTO">Pagamento</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Data</mat-label>
          <input matInput [matDatepicker]="data" formControlName="data" required />
          <mat-datepicker-toggle matIconSuffix [for]="data" />
          <mat-datepicker #data />
          <mat-error>Informe a data</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Minutos</mat-label>
          <input matInput type="number" formControlName="minutos" required />
          <mat-hint>{{
            form.value.tipo === 'AJUSTE' ? 'Negativo debita o saldo' : 'Debitados do saldo positivo'
          }}</mat-hint>
          <mat-error>{{
            form.value.tipo === 'AJUSTE'
              ? 'Informe minutos diferentes de zero'
              : 'Informe minutos positivos'
          }}</mat-error>
        </mat-form-field>
        <mat-form-field class="largo">
          <mat-label>Justificativa</mat-label>
          <textarea matInput formControlName="justificativa" rows="2" required></textarea>
          <mat-error>Informe a justificativa</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Voltar</button>
        <button mat-flat-button type="submit">Lançar</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    .campos {
      display: grid;
      grid-template-columns: 1fr 1fr;
      column-gap: 16px;
    }
    .largo {
      grid-column: 1 / -1;
    }
  `,
})
export class DialogoLancamento {
  private readonly dialogo = inject(MatDialogRef<DialogoLancamento, DadosLancamento>);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    tipo: ['AJUSTE' as TipoLancamento],
    data: [new Date(), Validators.required],
    minutos: [null as number | null, Validators.required],
    justificativa: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  protected confirmar(): void {
    const { tipo, data, minutos, justificativa } = this.form.getRawValue();
    const minutosValidos =
      minutos !== null &&
      Number.isInteger(minutos) &&
      (tipo === 'AJUSTE' ? minutos !== 0 : minutos > 0);
    if (!minutosValidos) {
      this.form.controls.minutos.setErrors({ minutos: true });
    }
    if (this.form.invalid || minutos === null) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogo.close({
      tipo,
      data: dataIso(data) as string,
      minutos,
      justificativa: justificativa.trim(),
    });
  }
}
