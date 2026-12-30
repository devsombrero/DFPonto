import { inject, Injectable } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { mensagemDeErro } from '../api/erro-api';

@Injectable({ providedIn: 'root' })
export class Notificacao {
  private readonly snackBar = inject(MatSnackBar);

  sucesso(mensagem: string): void {
    this.snackBar.open(mensagem, 'OK', { duration: 4000 });
  }

  erro(erro: unknown): void {
    this.snackBar.open(mensagemDeErro(erro), 'Fechar', {
      duration: 8000,
      panelClass: 'dfp-erro',
    });
  }
}
