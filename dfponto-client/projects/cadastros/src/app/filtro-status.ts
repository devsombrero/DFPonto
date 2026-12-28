import { Component, model } from '@angular/core';
import { MatButtonToggleModule } from '@angular/material/button-toggle';

@Component({
  selector: 'dfp-filtro-status',
  imports: [MatButtonToggleModule],
  template: `
    <mat-button-toggle-group
      [value]="status()"
      (change)="status.set($event.value)"
      aria-label="Filtrar por status"
      hideSingleSelectionIndicator
    >
      <mat-button-toggle value="">Todos</mat-button-toggle>
      <mat-button-toggle value="ATIVO">Ativos</mat-button-toggle>
      <mat-button-toggle value="INATIVO">Inativos</mat-button-toggle>
    </mat-button-toggle-group>
  `,
  styles: `
    :host {
      display: block;
      margin-bottom: 16px;
    }
  `,
})
export class FiltroStatus {
  readonly status = model('');
}
