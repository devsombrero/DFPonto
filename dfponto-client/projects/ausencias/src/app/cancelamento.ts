import { inject, Injectable } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { Notificacao } from '@dfponto/shared';
import { filter, Observable, switchMap, tap } from 'rxjs';
import { DadosJustificativa, DialogoJustificativa } from './dialogo-justificativa';

/** Pede o motivo e cancela; o registro continua na lista com status cancelado. */
@Injectable({ providedIn: 'root' })
export class Cancelamento {
  private readonly dialogo = inject(MatDialog);
  private readonly notificacao = inject(Notificacao);

  cancelar<T>(
    titulo: string,
    mensagem: string,
    enviar: (motivo: string) => Observable<T>,
  ): Observable<T> {
    return this.dialogo
      .open<DialogoJustificativa, DadosJustificativa, string>(DialogoJustificativa, {
        width: '480px',
        data: { titulo, mensagem, confirmar: 'Cancelar', rotulo: 'Motivo do cancelamento' },
      })
      .afterClosed()
      .pipe(
        filter((motivo): motivo is string => !!motivo),
        switchMap((motivo) => enviar(motivo)),
        tap({ error: (erro) => this.notificacao.erro(erro) }),
      );
  }
}
