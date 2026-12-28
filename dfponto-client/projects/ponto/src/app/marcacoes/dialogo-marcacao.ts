import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { dataIso } from '@dfponto/shared';
import { NovaMarcacao, OrigemMarcacao } from '../modelos';

export type DadosMarcacao = Omit<NovaMarcacao, 'vinculoId'>;

/** Ajuste é a correção de uma batida desconsiderada e exige justificativa (Portaria 671). */
@Component({
  selector: 'dfp-dialogo-marcacao',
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
    <h2 mat-dialog-title>Registrar marcação</h2>
    <form [formGroup]="form" (ngSubmit)="confirmar()">
      <mat-dialog-content class="campos">
        <mat-form-field>
          <mat-label>Data</mat-label>
          <input matInput [matDatepicker]="data" formControlName="data" required />
          <mat-datepicker-toggle matIconSuffix [for]="data" />
          <mat-datepicker #data />
          <mat-error>Informe a data</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Hora</mat-label>
          <input matInput type="time" formControlName="hora" required />
          <mat-error>Informe a hora</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Origem</mat-label>
          <mat-select formControlName="origem">
            @for (origem of origens; track origem) {
              <mat-option [value]="origem">{{ origem }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <mat-form-field class="largo">
          <mat-label>Justificativa</mat-label>
          <textarea matInput formControlName="justificativa" maxlength="500" rows="2"></textarea>
          <mat-error>Ajuste exige justificativa</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Voltar</button>
        <button mat-flat-button type="submit">Registrar</button>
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
export class DialogoMarcacao {
  private readonly dialogo = inject(MatDialogRef<DialogoMarcacao, DadosMarcacao>);
  protected readonly origens: OrigemMarcacao[] = ['WEB', 'REP', 'MOBILE', 'AJUSTE'];
  protected readonly form = inject(FormBuilder).nonNullable.group({
    data: [new Date(), Validators.required],
    hora: ['', Validators.required],
    origem: ['WEB' as OrigemMarcacao],
    justificativa: [''],
  });

  constructor() {
    this.form.controls.origem.valueChanges.subscribe((origem) => {
      const justificativa = this.form.controls.justificativa;
      justificativa.setValidators(
        origem === 'AJUSTE' ? [Validators.required, Validators.pattern(/\S/)] : [],
      );
      justificativa.updateValueAndValidity();
    });
  }

  protected confirmar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { data, hora, origem, justificativa } = this.form.getRawValue();
    this.dialogo.close({
      dataHora: `${dataIso(data)}T${hora}:00`,
      origem,
      justificativa: justificativa.trim() || undefined,
    });
  }
}
