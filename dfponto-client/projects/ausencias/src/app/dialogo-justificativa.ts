import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

export interface DadosJustificativa {
  titulo: string;
  mensagem: string;
  confirmar: string;
  rotulo?: string;
}

@Component({
  selector: 'dfp-dialogo-justificativa',
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ dados.titulo }}</h2>
    <form [formGroup]="form" (ngSubmit)="confirmar()">
      <mat-dialog-content>
        <p>{{ dados.mensagem }}</p>
        <mat-form-field class="campo">
          <mat-label>{{ dados.rotulo ?? 'Justificativa' }}</mat-label>
          <textarea
            matInput
            formControlName="justificativa"
            maxlength="500"
            rows="3"
            required
          ></textarea>
          <mat-error>Campo obrigatório</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Voltar</button>
        <button mat-flat-button type="submit">{{ dados.confirmar }}</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    .campo {
      width: 100%;
    }
  `,
})
export class DialogoJustificativa {
  protected readonly dados = inject<DadosJustificativa>(MAT_DIALOG_DATA);
  private readonly dialogo = inject(MatDialogRef<DialogoJustificativa, string>);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    justificativa: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  protected confirmar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogo.close(this.form.getRawValue().justificativa.trim());
  }
}
