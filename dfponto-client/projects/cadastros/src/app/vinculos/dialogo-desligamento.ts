import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { dataIso } from '@dfponto/shared';
import { Desligamento } from '../modelos';

@Component({
  selector: 'dfp-dialogo-desligamento',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatDatepickerModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  template: `
    <h2 mat-dialog-title>Desligar vínculo</h2>
    <form [formGroup]="form" (ngSubmit)="confirmar()">
      <mat-dialog-content>
        <p>Depois do desligamento o contrato não pode mais ser alterado.</p>
        <mat-form-field class="campo">
          <mat-label>Data de demissão</mat-label>
          <input matInput [matDatepicker]="data" formControlName="dataDemissao" required />
          <mat-datepicker-toggle matIconSuffix [for]="data" />
          <mat-datepicker #data />
          <mat-error>Informe a data</mat-error>
        </mat-form-field>
        <mat-form-field class="campo">
          <mat-label>Motivo</mat-label>
          <textarea matInput formControlName="motivoDesligamento" rows="3" required></textarea>
          <mat-error>Informe o motivo</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Voltar</button>
        <button mat-flat-button type="submit">Desligar</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    .campo {
      width: 100%;
    }
  `,
})
export class DialogoDesligamento {
  private readonly dialogo = inject(MatDialogRef<DialogoDesligamento, Desligamento>);
  protected readonly form = inject(FormBuilder).group({
    dataDemissao: [null as Date | null, Validators.required],
    motivoDesligamento: ['', Validators.required],
  });

  protected confirmar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { dataDemissao, motivoDesligamento } = this.form.getRawValue();
    this.dialogo.close({
      dataDemissao: dataIso(dataDemissao) as string,
      motivoDesligamento: (motivoDesligamento ?? '').trim(),
    });
  }
}
